package com.mgz.afp.parser;

import com.mgz.afp.exceptions.AFPParserException;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.ByteBuffer;

import static org.junit.jupiter.api.Assertions.*;

public class NegativeLengthTest {

    private static void assertCleanParserException(byte[] data, String messagePart) {
        AFPParserConfiguration config = new AFPParserConfiguration();
        config.setInputStream(new ByteArrayInputStream(data));
        config.setEscalateParsingErrors(true);
        AFPParser parser = new AFPParser(config);

        AFPParserException ex = assertThrows(AFPParserException.class, parser::parseNextSF,
                "Parser should throw AFPParserException for inconsistent structured field lengths");
        assertNull(ex.getCause(), "AFPParserException should not wrap a raw runtime exception: " + ex.getCause());
        assertTrue(ex.getMessage() != null && ex.getMessage().contains(messagePart),
                "Expected message to mention '" + messagePart + "' but was: " + ex.getMessage());
    }

    private static void assertCleanParserExceptionBuffer(byte[] data, String messagePart) {
        AFPParserConfiguration config = new AFPParserConfiguration();
        config.setByteBuffer(ByteBuffer.wrap(data));
        config.setEscalateParsingErrors(true);
        AFPParser parser = new AFPParser(config);

        AFPParserException ex = assertThrows(AFPParserException.class, parser::parseNextSF,
                "Parser should throw AFPParserException for inconsistent structured field lengths");
        assertNull(ex.getCause(), "AFPParserException should not wrap a raw runtime exception: " + ex.getCause());
        assertTrue(ex.getMessage() != null && ex.getMessage().contains(messagePart),
                "Expected message to mention '" + messagePart + "' but was: " + ex.getMessage());
    }

    @Test
    public void paddingLongerThanPayloadStream() {
        byte[] data = new byte[]{
            0x5A,
            0x00, 0x09, // SF length 9 (8 SFI + 1 payload)
            (byte)0xD3, (byte)0xA8, (byte)0xA8, // BDT
            0x08, // isPadded
            0x00, 0x00,
            0x05 // padding length 5 > gross payload 1
        };
        assertCleanParserException(data, "padding");
    }

    @Test
    public void paddingLongerThanPayloadBuffer() {
        byte[] data = new byte[]{
            0x5A,
            0x00, 0x09,
            (byte)0xD3, (byte)0xA8, (byte)0xA8,
            0x08,
            0x00, 0x00,
            0x05
        };
        assertCleanParserExceptionBuffer(data, "padding");
    }

    @Test
    public void paddedPayloadShorterThanPaddingLengthFieldStream() {
        byte[] data = new byte[]{
            0x5A,
            0x00, 0x09,
            (byte)0xD3, (byte)0xA8, (byte)0xA8,
            0x08, // isPadded
            0x00, 0x00,
            0x00 // 0 means 2-byte padding length follows, but payload is only 1 byte
        };
        assertCleanParserException(data, "padding");
    }

    @Test
    public void paddedPayloadShorterThanPaddingLengthFieldBuffer() {
        byte[] data = new byte[]{
            0x5A,
            0x00, 0x09,
            (byte)0xD3, (byte)0xA8, (byte)0xA8,
            0x08,
            0x00, 0x00,
            0x00
        };
        assertCleanParserExceptionBuffer(data, "padding");
    }

    @Test
    public void extensionLongerThanStructuredFieldStream() {
        byte[] data = new byte[]{
            0x5A,
            0x00, 0x08, // SF length 8, but extension makes introducer 12 bytes
            (byte)0xD3, (byte)0xA8, (byte)0xA8,
            (byte)0x80, // hasExtension
            0x00, 0x00,
            0x04, 0x00, 0x00, 0x00
        };
        assertCleanParserException(data, "length");
    }

    @Test
    public void extensionLongerThanStructuredFieldBuffer() {
        byte[] data = new byte[]{
            0x5A,
            0x00, 0x08,
            (byte)0xD3, (byte)0xA8, (byte)0xA8,
            (byte)0x80, // hasExtension
            0x00, 0x00,
            0x04, 0x00, 0x00, 0x00
        };
        assertCleanParserExceptionBuffer(data, "length");
    }
}
