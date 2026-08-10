/**
 * Feistel Cipher Implementation
 * Java implementation of a symmetric-key block cipher.
 */

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FeistelCipher{
    //Input the permutation P and S-box.
    static final int[] PERMUTATION = {16, 7, 20, 21, 29, 12, 28, 17, 1, 15, 23, 26, 5, 18, 31, 10, 2, 8, 24, 14, 32, 27, 3, 9, 19, 13, 30, 6, 22, 11, 4, 25};
    static final String[][] S = new String[][]{
            {"01100011", "01111100", "01110111", "01111011", "11110010", "01101011", "01101111", "11000101", "00110000", "00000001", "01100111", "00101011", "11111110", "11010111", "10101011", "01110110"},
            {"11001010", "10000010", "11001001", "01111101", "11111010", "01011001", "01000111", "11110000", "10101101", "11010100", "10100010", "10101111", "10011100", "10100100", "01110010", "11000000"},
            {"10110111", "11111101", "10010011", "00100110", "00110110", "00111111", "11110111", "11001100", "00110100", "10100101", "11100101", "11110001", "01110001", "11011000", "00110001", "00010101"},
            {"00000100", "11000111", "00100011", "11000011", "00011000", "10010110", "00000101", "10011010", "00000111", "00010010", "10000000", "11100010", "11101011", "00100111", "10110010", "01110101"},
            {"00001001", "10000011", "00101100", "00011010", "00011011", "01101110", "01011010", "10100000", "01010010", "00111011", "11010110", "10110011", "00101001", "11100011", "00101111", "10000100"},
            {"01010011", "11010001", "00000000", "11101101", "00100000", "11111100", "10110001", "01011011", "01101010", "11001011", "10111110", "00111001", "01001010", "01001100", "01011000", "11001111"},
            {"11010000", "11101111", "10101010", "11111011", "01000011", "01001101", "00110011", "10000101", "01000101", "11111001", "00000010", "01111111", "01010000", "00111100", "10011111", "10101000"},
            {"01010001", "10100011", "01000000", "10001111", "10010010", "10011101", "00111000", "11110101", "10111100", "10110110", "11011010", "00100001", "00010000", "11111111", "11110011", "11010010"},
            {"11001101", "00001100", "00010011", "11101100", "01011111", "10010111", "01000100", "00010111", "11000100", "10100111", "01111110", "00111101", "01100100", "01011101", "00011001", "01110011"},
            {"01100000", "10000001", "01001111", "11011100", "00100010", "00101010", "10010000", "10001000", "01000110", "11101110", "10111000", "00010100", "11011110", "01011110", "00001011", "11011011"},
            {"11100000", "00110010", "00111010", "00001010", "01001001", "00000110", "00100100", "01011100", "11000010", "11010011", "10101100", "01100010", "10010001", "10010101", "11100100", "01111001"},
            {"11100111", "11001000", "00110111", "01101101", "10001101", "11010101", "01001110", "10101001", "01101100", "01010110", "11110100", "11101010", "01100101", "01111010", "10101110", "00001000"},
            {"10111010", "01111000", "00100101", "00101110", "00011100", "10100110", "10110100", "11000110", "11101000", "11011101", "01110100", "00011111", "01001011", "10111101", "10001011", "10001010"},
            {"01110000", "00111110", "10110101", "01100110", "01001000", "00000011", "11110110", "00001110", "01100001", "00110101", "01010111", "10111001", "10000110", "11000001", "00011101", "10011110"},
            {"11100001", "11111000", "10011000", "00010001", "01101001", "11011001", "10001110", "10010100", "10011011", "00011110", "10000111", "11101001", "11001110", "01010101", "00101000", "11011111"},
            {"10001100", "10100001", "10001001", "00001101", "10111111", "11100110", "01000010", "01101000", "01000001", "10011001", "00101101", "00001111", "10110000", "01010100", "10111011", "00010110"}
    };

    //XOR two input binary.(If same, return 0; if different, return 1).
    public static String xorIt(String binary1, String binary2) {
        String result = "";
        for (int i = 0; i < binary1.length(); i++) {
            if (binary1.charAt(i) == binary2.charAt(i)) {
                result += "0";
            } else result += "1";
        }
        return result;
    }

    //Shift the input binary.(Save the first element, and then, put it in the back).
    public static String shiftIt(String binaryInput) {
        char firstElement = binaryInput.charAt(0);
        String rest = binaryInput.substring(1);
        return rest + firstElement;
    }

    //Permute the input binary as values of P.
    public static String permuteIt(String binaryInput) {
        String result = "";
        for (int i = 0; i < PERMUTATION.length; i++) {
            result += binaryInput.charAt(PERMUTATION[i] - 1);
        }
        return result;
    }

    //First, divide the input 8-bit string into two 4-bit substrings.
    //Then, convert these two substrings into decimal numbers.
    //In S-box, a string's position is determined by these decimal numbers.(row-first number; column-second number).
    public static String substitutionS(String binaryInput) {
        String row = binaryInput.substring(0, 4);
        String column = binaryInput.substring(4, 8);
        return S[Integer.parseInt(row, 2)][Integer.parseInt(column, 2)];
    }

    //This is my helper function. It splits input string into a given number of parts.
    private static String[] splitString(String binaryInput, int number) {
        String[] result = new String[number];
        int length = binaryInput.length() / number;
        for (int i = 0; i < number; i++) {
            result[i] = binaryInput.substring(length * i, length * (i + 1));
        }
        return result;
    }

    public static String functionF(String rightHalf, String subkey) {
        String result = "";
        //First, XOR the 32 input bits with the input key.
        String firstStep = xorIt(rightHalf, subkey);
        //Second, divide them into 4 parts (each part is 8 bits).
        String[] str = splitString(firstStep, 4);
        String[] secondStep = new String[4];
        //Third, based on each part of 8 bits, find another 8-bit of string in S-box it represents.
        for (int i = 0; i < 4; i++) {
            secondStep[i] = substitutionS(str[i]);
        }
        //Fourth, put four 8-bit substring into a 32 bits string.
        for (String element : secondStep) {
            result += element;
        }
        //Last, permute the 32 bits string.
        return permuteIt(result);
    }

    public static String encryptBlock(String block, String inputKey) {
        //First, use the keyScheduleTransform method to get subkeys.
        String[] subkey = keyScheduleTransform(inputKey);
        //Second, split the input block into left half and right half.
        String[] str = splitString(block, 2);
        String l = str[0];
        String r = str[1];
        //Third, for each round, applied function f to right half and the round key; then, XOR left half and the result; last, swap the left half and the right half.
        //Repeat the round 10 times.
        for (int i = 0; i < 10; i++) {
            String f = functionF(r, subkey[i]);
            String x = xorIt(l, f);
            l = r;
            r = x;
        }
        return l + r;
    }

    //Encryption and decryption are almost the same.
    //Difference: 1. use subkeys in a reverse order; 2. swap the left half and the right half.
    public static String decryptBlock(String block, String inputKey){
        String[] subkey = keyScheduleTransform(inputKey);
        String[] str = splitString(block, 2);
        String l = str[0];
        String r = str[1];
        for (int i = 0; i < 10; i++) {
            String f = functionF(l, subkey[9-i]);
            String x = xorIt(r, f);
            r = l;
            l = x;
        }
        return l + r;
    }

    //Divide the longBinaryInput into blocks (64 bits). Then, apply encryption to each block.
    public static String encryption(String longBinaryInput, String inputKey) {
        String result = "";
        long length = longBinaryInput.length();
        int remainder = (int) (length % 64);
        //If the last block doesn't have enough bits, use zero padding.
        if (remainder != 0) {
            for (int i = 0; i < (64 - remainder); i++) {
                longBinaryInput += "0";
            }
        }
        int num = (int) length / 64;
        if (num != 0) {
            String[] str = splitString(longBinaryInput, num);
            for (String s : str) {
                result += encryptBlock(s, inputKey);
            }
        } else {
            result += encryptBlock(longBinaryInput, inputKey);
        }
        return result;
    }

    //Divide the longBinaryInput into blocks (64 bits). Then, apply decryption to each block.
    public static String decryption(String longBinaryInput, String inputKey){
        String result = "";
        long length = longBinaryInput.length();
        int remainder = (int) (length % 64);
        int num = (int) length / 64;
        if (remainder == 0){
            String[] str = splitString(longBinaryInput, num);
            for (String s : str) {
                result += decryptBlock(s, inputKey);
            }
        }else {
            //Do not need padding, when decryption.
            String one = longBinaryInput.substring(0,num*64);
            String two = longBinaryInput.substring(num*64, (int) length);
            String[] str = splitString(one, num);
            str[num] = two;
            for (String s : str) {
                result += decryptBlock(s, inputKey);
            }
        }
        return result;
    }

    //Compute subkeys. Use a array to store all the subkeys.
    public static String[] keyScheduleTransform(String inputKey) {
        //Split.
        String[] str = splitString(inputKey, 2);
        String[] subKey = new String[10];
        String combine = "";
        String k = "";
        String c0 = str[0];
        String d0 = str[1];
        //Repeat 10 times to get k1 to k10.
        for (int i = 0; i < 10; i++) {
            //Apply transformation function.
            String c = shiftIt(c0);
            String d = shiftIt(d0);
            combine = c + d;
            k = combine.substring(0, 32);
            subKey[i] = k;
            c0 = c;
            d0 = d;
        }
        return subKey;
    }

    //Test cases.
    public static void runTests() {
        System.out.println("Running Tests:");
        String result1 = encryptBlock("1".repeat(64), "1".repeat(56));
        System.out.println("Output for: encryption(all ones, all ones)");
        System.out.println(result1);
        System.out.println("Output for: encryption(all zeros, all ones)");
        String result2 = encryptBlock("0".repeat(64), "1".repeat(56));
        System.out.println(result2);
        System.out.println("Output for: encryption(all zeros, all zeros)");
        String result3 = encryptBlock("0".repeat(64), "0".repeat(56));
        System.out.println(result3);
        System.out.println("Output for: encryption(block,all zeros)");
        String result4 = encryptBlock("1100110010000000000001110101111100010001100101111010001001001100", "0".repeat(56));
        System.out.println(result4);
        System.out.println("Output for: decryption(all ones, all ones)");
        String result5 = decryptBlock("1".repeat(64), "1".repeat(56));
        System.out.println(result5);
        System.out.println("Output for: decryption(all zeros, all ones)");
        String result6 = decryptBlock("0".repeat(64), "1".repeat(56));
        System.out.println(result6);
        System.out.println("Output for: decryption(all zeros, all zeros)");
        String result7 = decryptBlock("0".repeat(64), "0".repeat(56));
        System.out.println(result7);
        System.out.println("Output for: decryption(block,all ones)");
        String result8 = decryptBlock("0101011010001110111001000111100001001110010001100110000011110101", "1".repeat(56));
        System.out.println(result8);
        System.out.println("Output for: decryption(block,all zeros)");
        String result9 = decryptBlock("0011000101110111011100100101001001001101011010100110011111010111", "0".repeat(56));
        System.out.println(result9);
    }

    public static void main(String[] args) {
        runTests();
        Scanner s = new Scanner(System.in);
        System.out.println("Do you want to encrypt or decrypt (E/D)?");
        String answer = s.next();
        System.out.println("Do you want to encrypt or decrypt (E/D): "+ answer);

        System.out.println("Filename: ");
        String one = s.next();
        System.out.println("Filename: " + one);

        System.out.println("Secret key: ");
        String secret = s.next();
        System.out.println("Secret key: " + secret);

        System.out.println("Output file: ");
        String two = s.next();
        System.out.println("Output file: " + two);

        //Note: Due to the path I've set, please put the content to be encrypted in "data.txt" file. And the encrypted result will be written in "data1.txt" file.
        //Otherwise, please put the content to be decrypted in "data1.txt" file. And the decrypted result will be written in "data.txt" file.
        String filePath = one;
        String fileName = two;
        //Encryption.
        //char ➡️ int ➡️ binaryString (All binaryStrings should be 8-bit.)
        if (answer.equals("E")) {
            try {
                FileReader fileReader = new FileReader(filePath);
                BufferedReader bufferedReader = new BufferedReader(fileReader);
                String line;
                List<Character> charList = new ArrayList<>();
                while ((line = bufferedReader.readLine()) != null) {
                    for (int i = 0; i < line.length(); i++) {
                        charList.add(line.charAt(i));
                    }
                }
                List<Integer> intList = new ArrayList<>();
                for (char a : charList) {
                    intList.add((int) a);
                }
                List<String> binaryList = new ArrayList<>();
                for (int c : intList) {
                    String binaryString = Integer.toBinaryString(c);
                    int length = binaryString.length();
                    if (length != 8) {
                        binaryString = "0".repeat(8 - length) + binaryString;
                    }
                    binaryList.add(binaryString);
                }
                List<String> result = new ArrayList<>();
                for (String b : binaryList) {
                    result.add(encryption(b, secret));
                }
                bufferedReader.close();

                FileWriter fileWriter1 = new FileWriter(fileName);
                BufferedWriter bufferedWriter1 = new BufferedWriter(fileWriter1);
                for (String e : result) {
                    bufferedWriter1.write(e.toString());
                    bufferedWriter1.newLine();
                }
                bufferedWriter1.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            //Decryption.
            //decryption ➡️ divide the decrypted result into strings(8 bits) ➡️ int ➡️ char
        } if (answer.equals(("D"))){
            try {
                FileReader fileReader = new FileReader(fileName);
                BufferedReader bufferedReader = new BufferedReader(fileReader);
                String line;
                List<String> binaryInput = new ArrayList<>();
                while ((line = bufferedReader.readLine()) != null) {
                    binaryInput.add(line);
                }
                List<String> outPut = new ArrayList<>();
                for (String b : binaryInput) {
                    String first = decryption(b, secret);
                    String second[] = splitString(first,first.length()/8);
                    for (int i=0; i<second.length; i++){
                        String third = second[i];
                        int fourth = Integer.parseInt(third,2);
                        if (fourth != 0) {
                            char fifth = (char) fourth;
                            outPut.add(""+fifth);
                        }
                    }
                }
                bufferedReader.close();

                FileWriter fileWriter1 = new FileWriter(filePath);
                BufferedWriter bufferedWriter1 = new BufferedWriter(fileWriter1);
                for (String e : outPut) {
                    bufferedWriter1.write(e.toString());
                    bufferedWriter1.newLine();
                }
                bufferedWriter1.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}