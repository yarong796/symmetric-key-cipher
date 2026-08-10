# Symmetric-Key Cipher
A Java implementation of a symmetric-key block cipher for encrypting and decrypting text files.

## Overview
This project implements a custom 10-round Feistel network cipher in Java.
The cipher processes data in 64-bit blocks and supports:
- Text file encryption
- Text file decryption
- User-provided secret keys
- Binary data processing

## Algorithm
Each 64-bit block is divided into two 32-bit halves:

```text
L(i+1) = R(i)

R(i+1) = L(i) XOR f(R(i), k(i))
```

The round function includes:
1. XOR operation with the round key
2. S-box substitution
3. Bit permutation
