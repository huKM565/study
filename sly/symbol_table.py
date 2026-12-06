from dataclasses import dataclass

TYPE_INFO = {
    'Int': 4,
    'Double': 8,
    'Boolean': 4,
    'String': 4,
    'fun': 0,
}

class SymbolTable:

    @dataclass
    class Item:
        name: str
        type: str
        offset: int = 0

    def __init__(self):
        self.symbols: dict[str, SymbolTable.Item] = {}
        self._frame_used: int = 0

    def add(self, name: str, typ: str):
        if name in self.symbols:
            raise ValueError(f"Повторное объявление переменной с именем {name}")
        size = TYPE_INFO[typ]
        if size == 0:
            offset = 0
        else:
            self._frame_used += size
            offset = -self._frame_used
        self.symbols[name] = SymbolTable.Item(name, typ, offset)

    def lookup(self, name:str):
        return self.symbols.get(name, None)

    # Показать таблицу
    def show(self):
        for _, sym in self.symbols.items():
            print(f"  {sym}")