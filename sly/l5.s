section .data
    fmt_int:  db "%d", 10, 0
    fmt_bool: db "%d", 10, 0
    fmt_dbl:  db "%f", 10, 0
    fmt_str:  db "%s", 10, 0

extern printf
section .text
global main
main:
    push ebp
    mov ebp, esp
    sub esp, 32
    mov eax, 0
    mov dword [ebp-4], eax
    mov eax, 0
    mov dword [ebp-8], eax
L1:
    mov eax, dword [ebp-8]
    cmp eax, 9
    setle al
    movzx eax, al
    mov dword [ebp-12], eax
    mov eax, dword [ebp-12]
    cmp eax, 0
    setne al
    movzx eax, al
    cmp eax, 0
    je L2
    mov eax, dword [ebp-8]
    cmp eax, 5
    setl al
    movzx eax, al
    mov dword [ebp-16], eax
    mov eax, dword [ebp-16]
    cmp eax, 0
    setne al
    movzx eax, al
    cmp eax, 0
    je L3
    mov eax, dword [ebp-4]
    mov ecx, 1
    add eax, ecx
    mov dword [ebp-20], eax
    mov eax, dword [ebp-20]
    mov dword [ebp-4], eax
    jmp L4
L3:
    mov eax, dword [ebp-4]
    mov ecx, 2
    sub eax, ecx
    mov dword [ebp-24], eax
    mov eax, dword [ebp-24]
    mov dword [ebp-4], eax
L4:
    mov eax, dword [ebp-8]
    mov ecx, 1
    add eax, ecx
    mov dword [ebp-28], eax
    mov eax, dword [ebp-28]
    mov dword [ebp-8], eax
    jmp L1
L2:
    mov eax, dword [ebp-4]
    push eax
    push fmt_int
    call printf
    add esp, 8
    mov esp, ebp
    pop ebp
    xor eax, eax
    ret