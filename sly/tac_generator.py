class Quad:
    def __init__(self, op, arg1=None, arg2=None, result=None):
        self.op = op
        self.arg1 = arg1
        self.arg2 = arg2
        self.result = result

    def __repr__(self):
        return f"({self.op!r}, {self.arg1!r}, {self.arg2!r}, {self.result!r})"

class TACGenerator:
    def __init__(self):
        self.symbol_table = None
        self.code = []
        self.tmp_count = 0
        self.label_count = 0

    def emit(self, op, arg1=None, arg2=None, result=None):
        self.code.append(Quad(op, arg1, arg2, result))

    def new_tmp(self):
        while True:
            self.tmp_count += 1
            name = f"t{self.tmp_count}"
            if self.symbol_table.lookup(name) is None:
                return name

    def new_label(self):
        self.label_count += 1
        return f"L{self.label_count}"

    def generate(self, ast, symtable):
        self.symbol_table = symtable

        _, functions = ast

        for fn in functions:
            _, _, statements = fn
            for st in statements:
                self.gen_stmt(st)

        return self.code

    def gen_stmt(self, node):
        kind = node[0]

        if kind in ('var_decl', 'assign'):
            _, name, expr = node
            val = self.gen_expr(expr)
            self.emit('=', val, None, name)

        elif kind == 'if':
            _, cond, block, else_part = node

            l_else = self.new_label()
            l_end = self.new_label()

            self.gen_cond_jump(cond, l_else)

            for st in block:
                self.gen_stmt(st)

            self.emit('goto', None, None, l_end)
            self.emit('label', None, None, l_else)

            if else_part is not None:
                else_kind, else_body = else_part
                if else_kind == 'else':
                    for st in else_body:
                        self.gen_stmt(st)
                else:
                    self.gen_stmt(else_body)

            self.emit('label', None, None, l_end)

        elif kind == 'for':
            _, var, start, end, block = node
            start_val = self.gen_expr(start)
            end_val = self.gen_expr(end)

            self.emit('=', start_val, None, var)

            l_start = self.new_label()
            l_end = self.new_label()
            self.emit('label', None, None, l_start)

            cond_t = self.new_tmp()
            self.emit('<=', var, end_val, cond_t)
            self.emit('ifFalse', cond_t, None, l_end)

            for st in block:
                self.gen_stmt(st)

            step_t = self.new_tmp()
            self.emit('+', var, 1, step_t)
            self.emit('=', step_t, None, var)
            self.emit('goto', None, None, l_start)
            self.emit('label', None, None, l_end)

        elif kind == 'println':
            val = self.gen_expr(node[1])
            self.emit('param', val, None, None)
            self.emit('call', 'println', 1, None)

        else:
            raise ValueError(f"Неизвестный statement: {kind}")

    def gen_expr(self, node):
        kind = node[0]

        if kind in ('int', 'double', 'string', 'id'):
            return node[1]

        if kind in ('neg', 'not'):
            a = self.gen_expr(node[1])
            t = self.new_tmp()
            op = 'uminus' if kind == 'neg' else '!'
            self.emit(op, a, None, t)
            return t

        if kind in ('binop', 'cmp', 'logic'):
            _, op, lhs, rhs = node
            a = self.gen_expr(lhs)
            b = self.gen_expr(rhs)
            t = self.new_tmp()
            self.emit(op, a, b, t)
            return t

        raise ValueError(f"Неизвестное выражение: {kind}")

    def gen_cond_jump(self, cond, false_label):
        cond_val = self.gen_expr(cond)
        self.emit('ifFalse', cond_val, None, false_label)


def format_quad(q, idx=None):
    prefix = f"{idx:3}: " if idx is not None else ""
    op, a1, a2, r = q.op, q.arg1, q.arg2, q.result

    if op == 'label':
        return f"{prefix}{r}:"
    if op == 'goto':
        return f"{prefix}goto {r}"
    if op == 'ifFalse':
        return f"{prefix}ifFalse {a1} goto {r}"
    if op == 'param':
        return f"{prefix}param {a1}"
    if op == 'call':
        return f"{prefix}call {a1}, {a2}"
    if op == '=':
        return f"{prefix}{r} = {a1}"
    if op == 'uminus':
        return f"{prefix}{r} = -{a1}"
    if op == '!':
        return f"{prefix}{r} = !{a1}"
    return f"{prefix}{r} = {a1} {op} {a2}"


def print_tac(code):
    for i, q in enumerate(code):
        print(format_quad(q, i))
