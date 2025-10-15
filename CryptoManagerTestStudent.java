/*
 * Class: CMSC203 
 * Instructor: Huseyin Aygun
 * Due: 10/13/2025
 * Platform/compiler: Eclipse IDE
 * I pledge that I have completed the programming assignment independently.  
 * I have not copied the code from a student or any source.  
 * I have not given my code to any student.  
 * 
 * Name: Hudson Jones
 */
package lab3;

import static org.junit.Assert.*;
import org.junit.Test;

public class CryptoManagerTestStudent {

    @Test
    public void testIsStringInBounds_basic() {
        assertTrue(CryptoManager.isStringInBounds("HELLO_WORLD"));
        assertFalse(CryptoManager.isStringInBounds("hello")); // lowercase out of range
        assertFalse(CryptoManager.isStringInBounds("\nTAB")); // newline out of range
    }

    @Test
    public void testCaesar_roundTrip_variousKeys() {
        String plain = "ATTACK AT DAWN_2025";
        for (int k : new int[]{-128, -3, 0, 3, 63, 64, 127}) {
            String enc = CryptoManager.caesarEncryption(plain, k);
            String dec = CryptoManager.caesarDecryption(enc, k);
            assertEquals("Failed at key " + k, plain, dec);
        }
    }

    @Test
    public void testVigenere_roundTrip() {
        String plain = "MONTGOMERY 2025!";
        String key = "CIPHER";
        String enc = CryptoManager.vigenereEncryption(plain, key);
        String dec = CryptoManager.vigenereDecryption(enc, key);
        assertEquals(plain, dec);
    }

    @Test
    public void testPlayfair_roundTrip_repeatsAndOddLength() {
        String plain = "BALLOON PARTY";
        String key = "KEY_WORD";
        String enc = CryptoManager.playfairEncryption(plain, key);
        String dec = CryptoManager.playfairDecryption(enc, key);
        // Playfair may include filler characters; performing enc->dec should restore original sequence
        // except for inserted fillers which we cannot auto-remove without additional rules.
        // So re-encrypt the decrypted text and compare with enc (idempotent under our rules).
        String reenc = CryptoManager.playfairEncryption(dec, key);
        assertEquals(enc, reenc);
    }

    @Test
    public void testOutOfBoundsMessage_Vigenere_Caesar_Playfair() {
        String oob = "BAD\nLINE"; // contains newline, out of range
        String key = "ABC";
        assertEquals("The selected string is not in bounds, Try again.", CryptoManager.vigenereEncryption(oob, key));
        assertEquals("The selected string is not in bounds, Try again.", CryptoManager.playfairEncryption(oob, key));
        assertEquals("The selected string is not in bounds, Try again.", CryptoManager.caesarEncryption(oob, 5));
    }
}
