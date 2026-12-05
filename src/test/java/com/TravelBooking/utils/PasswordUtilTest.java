package com.TravelBooking.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Unit Test - PasswordUtil (PBKDF2-SHA256)")
class PasswordUtilTest {

    @Test
    @Tag("smoke")
    @DisplayName("TC_PASS_01: Hash tạo ra chuỗi đúng định dạng pbkdf2_sha256$210000$salt$hash")
    void shouldGenerateValidPbkdf2HashFormat() {
        String hashed = PasswordUtil.hash("Secret@123");

        assertAll("Kiểm tra định dạng chuỗi hash",
                () -> assertNotNull(hashed),
                () -> assertTrue(PasswordUtil.isHashed(hashed)),
                () -> assertEquals(4, hashed.split("\\$").length),
                () -> assertTrue(hashed.startsWith("pbkdf2_sha256$210000$"))
        );
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_PASS_02: Hash hai lần cùng mật khẩu cho ra salt và kết quả khác nhau")
    void shouldGenerateDifferentHashesForSamePassword() {
        String hash1 = PasswordUtil.hash("Pass1234");
        String hash2 = PasswordUtil.hash("Pass1234");

        assertNotEquals(hash1, hash2);
        assertTrue(PasswordUtil.verify("Pass1234", hash1));
        assertTrue(PasswordUtil.verify("Pass1234", hash2));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Abc12345", "TravelBooking@2026!", "P@ssw0rd_Long_String_72_Chars"})
    @Tag("regression")
    @DisplayName("TC_PASS_03: Verify trả về true với mật khẩu khớp hash")
    void shouldVerifyMatchingPasswords(String rawPassword) {
        String hashed = PasswordUtil.hash(rawPassword);
        assertTrue(PasswordUtil.verify(rawPassword, hashed));
    }

    @ParameterizedTest
    @CsvSource({
            "Abc12345, Abc12346",
            "Pass1234, pass1234",
            "Secret@1, ''"
    })
    @Tag("regression")
    @DisplayName("TC_PASS_04: Verify trả về false khi sai mật khẩu")
    void shouldRejectNonMatchingPasswords(String actual, String attempted) {
        String hashed = PasswordUtil.hash(actual);
        assertFalse(PasswordUtil.verify(attempted, hashed));
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_PASS_05: Verify xử lý an toàn đầu vào null và hash hỏng")
    void shouldHandleNullAndMalformedStoredHashSafely() {
        assertAll(
                () -> assertFalse(PasswordUtil.verify(null, PasswordUtil.hash("Pass1234"))),
                () -> assertFalse(PasswordUtil.verify("Pass1234", null)),
                () -> assertFalse(PasswordUtil.verify("Pass1234", "pbkdf2_sha256$invalid")),
                () -> assertFalse(PasswordUtil.verify("Pass1234", "pbkdf2_sha256$notanumber$abc$def")),
                () -> assertFalse(PasswordUtil.isHashed(null)),
                () -> assertFalse(PasswordUtil.isHashed("plaintext"))
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_PASS_06: Verify tương thích mật khẩu plaintext cũ trước khi nâng cấp hash")
    void shouldSupportLegacyPlaintextVerification() {
        assertTrue(PasswordUtil.verify("legacy123", "legacy123"));
        assertFalse(PasswordUtil.verify("wrong", "legacy123"));
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_PASS_07: Hash ném NullPointerException nếu rawPassword là null")
    void shouldThrowWhenHashingNullPassword() {
        assertThrows(NullPointerException.class, () -> PasswordUtil.hash(null));
    }
}
