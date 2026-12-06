import sys

from main import KotlinLexer
from parser import KotlinParser
from semantic_analyzer import KotlinSemanticAnalyzer
from symbol_table import SymbolTable
from tac_generator import TACGenerator


def align_up(value: int, align: int) -> int:
    return (value + align - 1) // align * align


class AssemblerGenerator:
    INT_SETCC = {
        '==': 'sete', '!=': 'setne',
        '>': 'setg', '<': 'setl',
        '>=': 'setge', '<=': 'setle',
    }
    DOUBLE_SETCC = {
        '==': 'sete', '!=': 'setne',
        '>': 'seta', '<': 'setb',
        '>=': 'setae', '<=': 'setbe',
    }

    def __init__(self):
        self.code: list[str] = []
        self.data: list[str] = []
        self.symtab: SymbolTable | None = None
        self._frame_size = 0
        self._double_pool: dict[str, str] = {}
        self._string_pool: dict[str, str] = {}
        self._pending_params: list = []

    def generate(self, tac_code, symbol_table: SymbolTable):
        self.code = []
        self.data = []
        self.symtab = symbol_table
        self._double_pool = {}
        self._string_pool = {}
        self._pending_params = []

        self.data.append("section .data")
        self.data.append('    fmt_int:  db "%d", 10, 0')
        self.data.append('    fmt_bool: db "%d", 10, 0')
        self.data.append('    fmt_dbl:  db "%f", 10, 0')
        self.data.append('    fmt_str:  db "%s", 10, 0')

        self.code.append("extern printf")
        self.code.append("section .text")
        self.code.append("global main")
        self.code.append("main:")

        self.gen_prologue()

        for quad in tac_code:
            self.gen_quad(quad)

        if self._pending_params:
            raise RuntimeError(
                f"В TAC остались param без call: {self._pending_params!r}"
            )

        self.gen_epilogue()

        return '\n'.join(self.data + [""] + self.code)

    def gen_prologue(self):
        self.code.append("    push ebp")
        self.code.append("    mov ebp, esp")

        used = max((-item.offset for item in self.symtab.symbols.values()), default=0)
        self._frame_size = align_up(used, 16)

        if self._frame_size:
            self.code.append(f"    sub esp, {self._frame_size}")

    def gen_epilogue(self):
        self.code.append("    mov esp, ebp")
        self.code.append("    pop ebp")
        self.code.append("    xor eax, eax")
        self.code.append("    ret")

    def gen_quad(self, quad):
        op = quad.op
        a1, a2, r = quad.arg1, quad.arg2, quad.result

        if op == 'label':
            self.code.append(f"{r}:")

        elif op == '=':
            self.gen_assign(a1, r)

        elif op in ('+', '-', '*', '/'):
            if self.is_double(a1) or self.is_double(a2):
                self.gen_binary_op_double(op, a1, a2, r)
            else:
                self.gen_binary_op_int(op, a1, a2, r)

        elif op == 'uminus':
            if self.is_double(a1):
                self._fld(a1)
                self.code.append("    fchs")
                self.code.append(f"    fstp qword {self._addr_of(r)}")
            else:
                self.load_to_reg(a1, "eax")
                self.code.append("    neg eax")
                self.store_from_reg("eax", r)

        elif op == '!':
            self._bool_to_eax(a1)
            self.code.append("    cmp eax, 0")
            self.code.append("    sete al")
            self.code.append("    movzx eax, al")
            self.store_from_reg("eax", r)

        elif op == 'ifFalse':
            self._bool_to_eax(a1)
            self.code.append("    cmp eax, 0")
            self.code.append(f"    je {r}")

        elif op == 'goto':
            self.code.append(f"    jmp {r}")

        elif op == 'param':
            self._pending_params.append(a1)

        elif op == 'call':
            self.gen_call(a1, a2, r)

        elif op in ('==', '!=', '>', '<', '>=', '<='):
            if self.is_double(a1) or self.is_double(a2):
                self.gen_compare_result_double(op, a1, a2, r)
            else:
                self.gen_compare_result_int(op, a1, a2, r)

        elif op in ('&&', '||', 'and', 'or'):
            self.gen_logical(op, a1, a2, r)

        else:
            raise ValueError(f"Неподдерживаемая операция TAC: {op}")

    def is_const(self, v) -> bool:
        return isinstance(v, (int, float)) and not isinstance(v, bool)

    def is_string_literal(self, v) -> bool:
        return isinstance(v, str) and len(v) >= 2 and v.startswith('"') and v.endswith('"')

    def is_double(self, v) -> bool:
        if self.is_const(v):
            return isinstance(v, float)
        if not isinstance(v, str) or self.is_string_literal(v):
            return False
        sym = self.symtab.lookup(v)
        return sym is not None and sym.type == 'Double'

    def is_string(self, v) -> bool:
        if self.is_string_literal(v):
            return True
        if not isinstance(v, str):
            return False
        sym = self.symtab.lookup(v)
        return sym is not None and sym.type == 'String'

    def is_bool(self, v) -> bool:
        if isinstance(v, bool):
            return True
        if not isinstance(v, str) or self.is_string_literal(v):
            return False
        sym = self.symtab.lookup(v)
        return sym is not None and sym.type == 'Boolean'

    def _addr_of(self, name: str) -> str:
        sym = self.symtab.lookup(name)
        if sym is None:
            raise ValueError(f"Неизвестное имя: {name!r}")
        return f"[ebp{sym.offset:+d}]"

    def mem_of(self, name: str) -> str:
        return f"dword {self._addr_of(name)}"

    def _int_operand(self, v) -> str:
        if self.is_const(v):
            return str(v)
        if self.is_string_literal(v):
            return self.string_const(v)
        return self.mem_of(v)

    def load_to_reg(self, v, reg: str):
        self.code.append(f"    mov {reg}, {self._int_operand(v)}")

    def store_from_reg(self, reg: str, name: str):
        self.code.append(f"    mov {self.mem_of(name)}, {reg}")

    def _fld(self, v):
        if self.is_const(v):
            if isinstance(v, float):
                lbl = self.double_const(v)
                self.code.append(f"    fld qword [{lbl}]")
            else:
                self.code.append(f"    push dword {v}")
                self.code.append("    fild dword [esp]")
                self.code.append("    add esp, 4")
        elif self.is_double(v):
            self.code.append(f"    fld qword {self._addr_of(v)}")
        else:
            self.code.append(f"    fild dword {self._addr_of(v)}")

    def double_const(self, value: float) -> str:
        key = repr(float(value))
        if key in self._double_pool:
            return self._double_pool[key]
        lbl = f"dbl_{len(self._double_pool)}"
        self._double_pool[key] = lbl
        self.data.append(f"    {lbl}: dq {value!r}")
        return lbl

    def _format_db_string(self, literal: str) -> str:
        inner = literal[1:-1]
        escapes = {'n': 10, 't': 9, 'r': 13, '\\': 92, '"': 34}
        parts = []
        buf = []
        i = 0
        while i < len(inner):
            ch = inner[i]
            if ch == '\\' and i + 1 < len(inner) and inner[i + 1] in escapes:
                if buf:
                    parts.append('"' + ''.join(buf) + '"')
                    buf = []
                parts.append(str(escapes[inner[i + 1]]))
                i += 2
            else:
                buf.append(ch)
                i += 1
        if buf:
            parts.append('"' + ''.join(buf) + '"')
        parts.append('0')
        return ', '.join(parts)

    def string_const(self, literal: str) -> str:
        if literal in self._string_pool:
            return self._string_pool[literal]
        lbl = f"str_{len(self._string_pool)}"
        self._string_pool[literal] = lbl
        self.data.append(f"    {lbl}: db {self._format_db_string(literal)}")
        return lbl

    def _bool_to_eax(self, v):
        self.load_to_reg(v, "eax")
        self.code.append("    cmp eax, 0")
        self.code.append("    setne al")
        self.code.append("    movzx eax, al")

    def gen_assign(self, value, variable):
        if self.is_double(variable):
            self._fld(value)
            self.code.append(f"    fstp qword {self._addr_of(variable)}")
        else:
            self.load_to_reg(value, "eax")
            self.store_from_reg("eax", variable)

    def gen_binary_op_int(self, op, a1, a2, result):
        self.load_to_reg(a1, "eax")
        if self.is_const(a2):
            self.code.append(f"    mov ecx, {a2}")
            b2 = "ecx"
        else:
            b2 = self.mem_of(a2)

        if op == '+':
            self.code.append(f"    add eax, {b2}")
        elif op == '-':
            self.code.append(f"    sub eax, {b2}")
        elif op == '*':
            self.code.append(f"    imul eax, {b2}")
        elif op == '/':
            self.code.append("    cdq")
            self.code.append(f"    idiv {b2}")

        self.store_from_reg("eax", result)

    def gen_binary_op_double(self, op, a1, a2, result):
        self._fld(a1)
        self._fld(a2)
        ops = {'+': 'faddp', '-': 'fsubp', '*': 'fmulp', '/': 'fdivp'}
        self.code.append(f"    {ops[op]} st1, st0")
        self.code.append(f"    fstp qword {self._addr_of(result)}")

    def gen_compare_result_int(self, op, a1, a2, result):
        self.load_to_reg(a1, "eax")
        self.code.append(f"    cmp eax, {self._int_operand(a2)}")
        self.code.append(f"    {self.INT_SETCC[op]} al")
        self.code.append("    movzx eax, al")
        self.store_from_reg("eax", result)

    def gen_compare_result_double(self, op, a1, a2, result):
        self._fld(a2)
        self._fld(a1)
        self.code.append("    fcomip st0, st1")
        self.code.append("    fstp st0")
        self.code.append(f"    {self.DOUBLE_SETCC[op]} al")
        self.code.append("    movzx eax, al")
        self.store_from_reg("eax", result)

    def gen_logical(self, op, a1, a2, result):
        self._bool_to_eax(a1)
        self.code.append("    mov ecx, eax")
        self._bool_to_eax(a2)
        instr = "and" if op in ('&&', 'and') else "or"
        self.code.append(f"    {instr} eax, ecx")
        self.store_from_reg("eax", result)

    def gen_call(self, func_name, arg_count, result):
        params = self._pending_params
        self._pending_params = []

        if len(params) != arg_count:
            raise RuntimeError(
                f"param/call mismatch для {func_name}: "
                f"param={len(params)}, arg_count={arg_count}"
            )

        if func_name not in ('println', 'print'):
            raise ValueError(f"Неизвестная функция: {func_name}")
        if arg_count != 1:
            raise NotImplementedError(f"{func_name} с несколькими аргументами не поддержан")

        v = params[0]
        if self.is_double(v):
            self._fld(v)
            self.code.append("    sub esp, 8")
            self.code.append("    fstp qword [esp]")
            self.code.append("    push fmt_dbl")
            self.code.append("    call printf")
            self.code.append("    add esp, 12")
            return

        if self.is_string(v):
            fmt = "fmt_str"
        elif self.is_bool(v):
            fmt = "fmt_bool"
        else:
            fmt = "fmt_int"
        self.load_to_reg(v, "eax")
        self.code.append("    push eax")
        self.code.append(f"    push {fmt}")
        self.code.append("    call printf")
        self.code.append("    add esp, 8")


if __name__ == '__main__':
    filename = sys.argv[1]

    try:
        with open(filename, 'r', encoding='utf-8') as f:
            code = f.read()

        lexer = KotlinLexer()
        parser = KotlinParser()
        ast = parser.parse(lexer.tokenize(code))

        semantic_analyzer = KotlinSemanticAnalyzer()
        table = semantic_analyzer.analyze(ast)

        tac_generator = TACGenerator()
        tac = tac_generator.generate(ast, table)

        assembler_generator = AssemblerGenerator()
        asm = assembler_generator.generate(tac, table)

        if len(sys.argv) > 2:
            out_file = sys.argv[2]
            with open(out_file, 'w', encoding='utf-8') as f:
                f.write(asm)
            print(f"Ассемблерный код записан в {out_file}")
        else:
            print('Ассемблерный код:')
            print(asm)

    except FileNotFoundError:
        print(f"Ошибка: файл '{filename}' не найден")
    except (ValueError, SyntaxError, RuntimeError) as e:
        print(f'Разбор завершился с ошибками: {e}')
        sys.exit(1)
