package lab3;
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
public class CryptoManager {

    private static final char LOWER_RANGE = ' ';
    private static final char UPPER_RANGE = '_';
    private static final int RANGE = UPPER_RANGE - LOWER_RANGE + 1;
    private static final String OUT_OF_BOUNDS_MSG = "The selected string is not in bounds, Try again.";

    /** Returns true if every char in plainText lies in [LOWER_RANGE, UPPER_RANGE]. */
    public static boolean isStringInBounds(String plainText) {
        if (plainText == null) return false;
        for (int i = 0; i < plainText.length(); i++) {
            char c = plainText.charAt(i);
            if (c < LOWER_RANGE || c > UPPER_RANGE) return false;
        }
        return true;
    }

    /** Encrypts using Vigenere over the 64-char range. */
    public static String vigenereEncryption(String plainText, String key) {
        if (!isStringInBounds(plainText)) return OUT_OF_BOUNDS_MSG;
        if (key == null || key.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(plainText.length());
        for (int i = 0; i < plainText.length(); i++) {
            char p = plainText.charAt(i);
            char k = key.charAt(i % key.length());
            int pPos = p - LOWER_RANGE;
            int kPos = k - LOWER_RANGE;
            int enc = mod(pPos + kPos, RANGE);
            sb.append((char)(enc + LOWER_RANGE));
        }
        return sb.toString();
    }

    /** Decrypts Vigenere over the 64-char range. */
    public static String vigenereDecryption(String encryptedText, String key) {
        if (encryptedText == null || encryptedText.isEmpty()) return encryptedText == null ? "" : "";
        if (key == null || key.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(encryptedText.length());
        for (int i = 0; i < encryptedText.length(); i++) {
            char e = encryptedText.charAt(i);
            char k = key.charAt(i % key.length());
            int ePos = e - LOWER_RANGE;
            int kPos = k - LOWER_RANGE;
            int dec = mod(ePos - kPos, RANGE);
            sb.append((char)(dec + LOWER_RANGE));
        }
        return sb.toString();
    }

    /** Encrypts using Playfair with an 8x8 table over the allowed range. */
    public static String playfairEncryption(String plainText, String key) {
        if (!isStringInBounds(plainText)) return OUT_OF_BOUNDS_MSG;
        if (key == null) key = "";
        char[][] table = buildPlayfairTable(key);
        int[] pos = new int[UPPER_RANGE + 1]; // maps char -> index 0..63
        fillPositions(table, pos);

        String prepared = preparePlayfairPlaintext(plainText);
        StringBuilder out = new StringBuilder(prepared.length());
        for (int i = 0; i < prepared.length(); i += 2) {
            char a = prepared.charAt(i);
            char b = prepared.charAt(i + 1);
            int ai = pos[a];
            int bi = pos[b];
            int ar = ai / 8, ac = ai % 8;
            int br = bi / 8, bc = bi % 8;
            if (ar == br) {
                // same row: shift right
                ac = (ac + 1) % 8;
                bc = (bc + 1) % 8;
            } else if (ac == bc) {
                // same column: shift down
                ar = (ar + 1) % 8;
                br = (br + 1) % 8;
            } else {
                // rectangle: swap columns
                int tmp = ac;
                ac = bc;
                bc = tmp;
            }
            out.append(table[ar][ac]).append(table[br][bc]);
        }
        return out.toString();
    }

    /** Decrypts Playfair with the same 8x8 table. */
    public static String playfairDecryption(String encryptedText, String key) {
        if (encryptedText == null || encryptedText.isEmpty()) return encryptedText == null ? "" : "";
        if (encryptedText.length() % 2 != 0) {
            // If odd, ignore last solitary char for safety
            encryptedText = encryptedText.substring(0, encryptedText.length() - 1);
        }
        if (key == null) key = "";
        char[][] table = buildPlayfairTable(key);
        int[] pos = new int[UPPER_RANGE + 1];
        fillPositions(table, pos);

        StringBuilder out = new StringBuilder(encryptedText.length());
        for (int i = 0; i < encryptedText.length(); i += 2) {
            char a = encryptedText.charAt(i);
            char b = encryptedText.charAt(i + 1);
            int ai = pos[a];
            int bi = pos[b];
            int ar = ai / 8, ac = ai % 8;
            int br = bi / 8, bc = bi % 8;
            if (ar == br) {
                // same row: shift left
                ac = (ac + 7) % 8;
                bc = (bc + 7) % 8;
            } else if (ac == bc) {
                // same column: shift up
                ar = (ar + 7) % 8;
                br = (br + 7) % 8;
            } else {
                // rectangle: swap columns
                int tmp = ac;
                ac = bc;
                bc = tmp;
            }
            out.append(table[ar][ac]).append(table[br][bc]);
        }
        return out.toString();
    }

    /** Encrypts using Caesar shift over the 64-char range. */
    public static String caesarEncryption(String plainText, int key) {
        if (!isStringInBounds(plainText)) return OUT_OF_BOUNDS_MSG;
        StringBuilder sb = new StringBuilder(plainText.length());
        int k = mod(key, RANGE);
        for (int i = 0; i < plainText.length(); i++) {
            int p = plainText.charAt(i) - LOWER_RANGE;
            int enc = mod(p + k, RANGE);
            sb.append((char)(enc + LOWER_RANGE));
        }
        return sb.toString();
    }

    /** Decrypts Caesar shift over the 64-char range. */
    public static String caesarDecryption(String encryptedText, int key) {
        if (encryptedText == null || encryptedText.isEmpty()) return encryptedText == null ? "" : "";
        StringBuilder sb = new StringBuilder(encryptedText.length());
        int k = mod(key, RANGE);
        for (int i = 0; i < encryptedText.length(); i++) {
            int e = encryptedText.charAt(i) - LOWER_RANGE;
            int dec = mod(e - k, RANGE);
            sb.append((char)(dec + LOWER_RANGE));
        }
        return sb.toString();
    }

    // --------------------- Helpers ---------------------

    private static int mod(int x, int m) {
        int r = x % m;
        return (r < 0) ? r + m : r;
    }

    /** Builds an 8x8 Playfair table from key then remaining allowed characters, no duplicates. */
    private static char[][] buildPlayfairTable(String key) {
        boolean[] seen = new boolean[UPPER_RANGE + 1];
        char[] linear = new char[64];
        int idx = 0;

        if (key != null) {
            for (int i = 0; i < key.length(); i++) {
                char c = key.charAt(i);
                if (c < LOWER_RANGE || c > UPPER_RANGE) continue; // ignore out-of-range key chars
                if (!seen[c]) {
                    seen[c] = true;
                    linear[idx++] = c;
                    if (idx == 64) break;
                }
            }
        }
        for (char c = LOWER_RANGE; idx < 64 && c <= UPPER_RANGE; c++) {
            if (!seen[c]) {
                seen[c] = true;
                linear[idx++] = c;
            }
        }
        char[][] grid = new char[8][8];
        idx = 0;
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                grid[r][c] = linear[idx++];
            }
        }
        return grid;
    }

    /** Fills a map from character -> 0..63 position for quick lookup. */
    private static void fillPositions(char[][] table, int[] pos) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                pos[table[r][c]] = r * 8 + c;
            }
        }
    }

    /** Prepares plaintext for Playfair: creates digraphs, inserts filler between duplicates, pads odd length. */
    private static String preparePlayfairPlaintext(String text) {
        if (text == null || text.isEmpty()) return "";
        StringBuilder cleaned = new StringBuilder();
        // Keep text as-is (already uppercase and within range), do not strip spaces
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            cleaned.append(c);
        }
        StringBuilder out = new StringBuilder();
        char fillerDefault = 'X';
        for (int i = 0; i < cleaned.length();) {
            char a = cleaned.charAt(i);
            char b;
            if (i + 1 < cleaned.length()) {
                b = cleaned.charAt(i + 1);
                if (a == b) {
                    char filler = (a == fillerDefault) ? 'Q' : fillerDefault;
                    out.append(a).append(filler);
                    i += 1; // only consume first char; re-evaluate with inserted filler
                } else {
                    out.append(a).append(b);
                    i += 2;
                }
            } else {
                // last single char -> pad
                char filler = (a == fillerDefault) ? 'Q' : fillerDefault;
                out.append(a).append(filler);
                i += 1;
            }
        }
        // ensure even length
        if (out.length() % 2 != 0) {
            out.append(fillerDefault == 'X' ? 'Q' : 'X');
        }
        return out.toString();
    }
}
