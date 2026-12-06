section .data
    fmt_int:  db "%d", 10, 0
    fmt_bool: db "%d", 10, 0
    fmt_dbl:  db "%f", 10, 0
    fmt_str:  db "%s", 10, 0
    dbl_0: dq 12.932
    dbl_1: dq 3.0
    str_0: db "Vetka if", 0
    dbl_2: dq 23.222
    dbl_3: dq 123.2123
    dbl_4: dq 3.111
    str_1: db "Vetka else if", 0
    str_2: db "Vetka else", 0
    str_3: db "Hello", 0
    str_4: db "Loop", 0

extern printf
section .text
global main
main:
    push ebp
    mov ebp, esp
    sub esp, 256
    mov eax, 0
    mov dword [ebp-4], eax
    fld qword [dbl_0]
    push dword 912
    fild dword [esp]
    add esp, 4
    fmulp st1, st0
    fstp qword [ebp-24]
    mov eax, 932
    mov ecx, 21
    sub eax, ecx
    mov dword [ebp-28], eax
    fild dword [ebp-28]
    fld qword [dbl_1]
    fdivp st1, st0
    fstp qword [ebp-36]
    fld qword [ebp-24]
    fld qword [ebp-36]
    faddp st1, st0
    fstp qword [ebp-44]
    fld qword [ebp-44]
    fstp qword [ebp-12]
    mov eax, 0
    cmp eax, 0
    setg al
    movzx eax, al
    mov dword [ebp-48], eax
    mov eax, dword [ebp-48]
    cmp eax, 0
    setne al
    movzx eax, al
    cmp eax, 0
    je L1
    mov eax, str_0
    push eax
    push fmt_str
    call printf
    add esp, 8
    jmp L2
L1:
    mov eax, 12321
    mov ecx, 212
    add eax, ecx
    mov dword [ebp-52], eax
    fild dword [ebp-52]
    fld qword [dbl_2]
    fsubp st1, st0
    fstp qword [ebp-60]
    fld qword [dbl_3]
    fld qword [ebp-12]
    faddp st1, st0
    fstp qword [ebp-68]
    fld qword [ebp-12]
    fld qword [ebp-68]
    fmulp st1, st0
    fstp qword [ebp-76]
    fld qword [ebp-76]
    fld qword [dbl_4]
    fdivp st1, st0
    fstp qword [ebp-84]
    fld qword [ebp-60]
    fld qword [ebp-84]
    faddp st1, st0
    fstp qword [ebp-92]
    push dword 10000
    fild dword [esp]
    add esp, 4
    fld qword [ebp-92]
    fcomip st0, st1
    fstp st0
    setae al
    movzx eax, al
    mov dword [ebp-96], eax
    mov eax, 12312
    mov ecx, 2321
    add eax, ecx
    mov dword [ebp-100], eax
    mov eax, 1123212
    mov ecx, 23
    imul eax, ecx
    mov dword [ebp-104], eax
    mov eax, 121321
    mov ecx, 23
    sub eax, ecx
    mov dword [ebp-108], eax
    mov eax, dword [ebp-104]
    imul eax, dword [ebp-108]
    mov dword [ebp-112], eax
    mov eax, dword [ebp-100]
    sub eax, dword [ebp-112]
    mov dword [ebp-116], eax
    fld qword [ebp-12]
    push dword 2
    fild dword [esp]
    add esp, 4
    fmulp st1, st0
    fstp qword [ebp-124]
    push dword 9999
    fild dword [esp]
    add esp, 4
    fld qword [ebp-124]
    faddp st1, st0
    fstp qword [ebp-132]
    fld qword [ebp-132]
    fild dword [ebp-116]
    fcomip st0, st1
    fstp st0
    seta al
    movzx eax, al
    mov dword [ebp-136], eax
    mov eax, dword [ebp-96]
    cmp eax, 0
    setne al
    movzx eax, al
    mov ecx, eax
    mov eax, dword [ebp-136]
    cmp eax, 0
    setne al
    movzx eax, al
    or eax, ecx
    mov dword [ebp-140], eax
    mov eax, dword [ebp-140]
    cmp eax, 0
    setne al
    movzx eax, al
    cmp eax, 0
    je L3
    mov eax, str_1
    push eax
    push fmt_str
    call printf
    add esp, 8
    jmp L4
L3:
    mov eax, 12321
    mov ecx, 212
    add eax, ecx
    mov dword [ebp-144], eax
    fild dword [ebp-144]
    fld qword [dbl_2]
    fsubp st1, st0
    fstp qword [ebp-152]
    fld qword [dbl_3]
    fld qword [ebp-12]
    faddp st1, st0
    fstp qword [ebp-160]
    fld qword [ebp-12]
    fld qword [ebp-160]
    fmulp st1, st0
    fstp qword [ebp-168]
    fld qword [ebp-168]
    fld qword [dbl_4]
    fdivp st1, st0
    fstp qword [ebp-176]
    fld qword [ebp-152]
    fld qword [ebp-176]
    faddp st1, st0
    fstp qword [ebp-184]
    push dword 10000
    fild dword [esp]
    add esp, 4
    fld qword [ebp-184]
    fcomip st0, st1
    fstp st0
    setae al
    movzx eax, al
    mov dword [ebp-188], eax
    mov eax, 12312
    mov ecx, 2321
    add eax, ecx
    mov dword [ebp-192], eax
    mov eax, 1123212
    mov ecx, 23
    imul eax, ecx
    mov dword [ebp-196], eax
    mov eax, 121321
    mov ecx, 23
    sub eax, ecx
    mov dword [ebp-200], eax
    mov eax, dword [ebp-196]
    imul eax, dword [ebp-200]
    mov dword [ebp-204], eax
    mov eax, dword [ebp-192]
    sub eax, dword [ebp-204]
    mov dword [ebp-208], eax
    fld qword [ebp-12]
    push dword 2
    fild dword [esp]
    add esp, 4
    fmulp st1, st0
    fstp qword [ebp-216]
    push dword 9999
    fild dword [esp]
    add esp, 4
    fld qword [ebp-216]
    faddp st1, st0
    fstp qword [ebp-224]
    fld qword [ebp-224]
    fild dword [ebp-208]
    fcomip st0, st1
    fstp st0
    seta al
    movzx eax, al
    mov dword [ebp-228], eax
    mov eax, dword [ebp-188]
    cmp eax, 0
    setne al
    movzx eax, al
    mov ecx, eax
    mov eax, dword [ebp-228]
    cmp eax, 0
    setne al
    movzx eax, al
    or eax, ecx
    mov dword [ebp-232], eax
    mov eax, dword [ebp-232]
    cmp eax, 0
    setne al
    movzx eax, al
    cmp eax, 0
    je L5
    mov eax, str_1
    push eax
    push fmt_str
    call printf
    add esp, 8
    jmp L6
L5:
    mov eax, str_2
    push eax
    push fmt_str
    call printf
    add esp, 8
L6:
L4:
L2:
    mov eax, 10
    mov ecx, 2
    add eax, ecx
    mov dword [ebp-236], eax
    mov eax, 0
    mov dword [ebp-16], eax
L7:
    mov eax, dword [ebp-16]
    cmp eax, dword [ebp-236]
    setle al
    movzx eax, al
    mov dword [ebp-240], eax
    mov eax, dword [ebp-240]
    cmp eax, 0
    setne al
    movzx eax, al
    cmp eax, 0
    je L8
    mov eax, dword [ebp-16]
    cmp eax, 9
    setne al
    movzx eax, al
    mov dword [ebp-244], eax
    push dword 10000
    fild dword [esp]
    add esp, 4
    fld qword [ebp-12]
    fcomip st0, st1
    fstp st0
    setb al
    movzx eax, al
    mov dword [ebp-248], eax
    mov eax, dword [ebp-244]
    cmp eax, 0
    setne al
    movzx eax, al
    mov ecx, eax
    mov eax, dword [ebp-248]
    cmp eax, 0
    setne al
    movzx eax, al
    and eax, ecx
    mov dword [ebp-252], eax
    mov eax, dword [ebp-252]
    cmp eax, 0
    setne al
    movzx eax, al
    cmp eax, 0
    je L9
    mov eax, str_3
    push eax
    push fmt_str
    call printf
    add esp, 8
    mov eax, str_4
    push eax
    push fmt_str
    call printf
    add esp, 8
    jmp L10
L9:
L10:
    mov eax, dword [ebp-16]
    mov ecx, 1
    add eax, ecx
    mov dword [ebp-256], eax
    mov eax, dword [ebp-256]
    mov dword [ebp-16], eax
    jmp L7
L8:
    mov esp, ebp
    pop ebp
    xor eax, eax
    ret