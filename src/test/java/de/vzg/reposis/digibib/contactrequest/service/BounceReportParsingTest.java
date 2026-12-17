/*
 * This file is part of ***  M y C o R e  ***
 * See http://www.mycore.de/ for details.
 *
 * MyCoRe is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * MyCoRe is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with MyCoRe.  If not, see <http://www.gnu.org/licenses/>.
 */

package de.vzg.reposis.digibib.contactrequest.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import org.eclipse.angus.mail.dsn.MultipartReport;
import org.junit.Test;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;

public class BounceReportParsingTest {

    private static final String ATTEMPT_ID = "0b7c6b5e-1f0a-4f5e-9a51-3c3e7c2b9d10";

    private static final String RETURNED_MESSAGE = """
        From: <contactor@example.org>
        To: <unknown@example.com>
        Subject: Kontaktanfrage
        X-Contact-Attempt-ID: %s
        Content-Type: text/plain; charset=UTF-8

        Hello
        """.formatted(ATTEMPT_ID);

    private static final String BOUNCE = """
        From: Mail Delivery System <MAILER-DAEMON@example.org>
        To: <contactor@example.org>
        Subject: Undelivered Mail Returned to Sender
        MIME-Version: 1.0
        Content-Type: multipart/report; report-type=delivery-status; boundary="BOUNDARY"

        --BOUNDARY
        Content-Type: text/plain; charset=us-ascii

        Your message could not be delivered.

        --BOUNDARY
        Content-Type: message/delivery-status

        Reporting-MTA: dns; mail.example.org

        Final-Recipient: rfc822; unknown@example.com
        Action: failed
        Status: 5.1.1

        --BOUNDARY
        Content-Type: %s

        %s
        --BOUNDARY--
        """;

    @Test
    public void testReturnedMessage() throws Exception {
        assertAttemptId(parse(BOUNCE.formatted("message/rfc822", RETURNED_MESSAGE)));
    }

    @Test
    public void testReturnedHeaders() throws Exception {
        assertAttemptId(parse(BOUNCE.formatted("text/rfc822-headers", RETURNED_MESSAGE)));
    }

    private static MimeMessage parse(String raw) throws Exception {
        final String crlf = raw.replace("\n", "\r\n");
        return new MimeMessage(Session.getInstance(new Properties()),
            new ByteArrayInputStream(crlf.getBytes(StandardCharsets.US_ASCII)));
    }

    private static void assertAttemptId(MimeMessage bounce) throws Exception {
        assertTrue(bounce.isMimeType("multipart/report"));
        final Object content = bounce.getContent();
        assertTrue(content.getClass().getName(), content instanceof MultipartReport);
        final MimeMessage returned = ((MultipartReport) content).getReturnedMessage();
        assertNotNull(returned);
        assertEquals(ATTEMPT_ID, returned.getHeader("X-Contact-Attempt-ID", null));
    }
}
