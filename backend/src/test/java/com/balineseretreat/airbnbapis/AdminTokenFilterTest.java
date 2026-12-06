package com.balineseretreat.airbnbapis;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class AdminTokenFilterTest {
    private static final String TOKEN = "0123456789abcdef0123456789abcdef";

    @Test
    void rejectsMissingWrongAndUnconfiguredTokensForEveryWriteMethod() throws Exception {
        for (String method : new String[]{"POST", "PUT", "DELETE", "PATCH"}) {
            for (String token : new String[]{"", TOKEN}) {
                for (String header : new String[]{"", "Bearer wrong", "Bearer " + TOKEN}) {
                    if (token.equals(TOKEN) && header.equals("Bearer " + TOKEN)) continue;
                    var request = new MockHttpServletRequest(method, "/api/images/1");
                    if (!header.isEmpty()) request.addHeader("Authorization", header);
                    var response = new MockHttpServletResponse();
                    new AdminTokenFilter(token).doFilter(request, response,
                            (req, res) -> fail("Unauthorized write reached controller"));
                    assertEquals(401, response.getStatus());
                }
            }
        }
    }

    @Test
    void allowsAuthorizedWritesAndPublicReads() throws Exception {
        for (String method : new String[]{"GET", "HEAD", "OPTIONS", "POST", "PUT", "DELETE"}) {
            var request = new MockHttpServletRequest(method, "/api/images");
            if (!isReadMethod(method)) request.addHeader("Authorization", "Bearer " + TOKEN);
            var reached = new AtomicBoolean();
            new AdminTokenFilter(TOKEN).doFilter(request, new MockHttpServletResponse(),
                    (req, res) -> reached.set(true));
            assertTrue(reached.get());
        }
    }

    private boolean isReadMethod(String method) {
        return method.equals("GET") || method.equals("HEAD") || method.equals("OPTIONS");
    }

    @Test
    void rejectsWeakConfiguration() {
        assertThrows(IllegalArgumentException.class, () -> new AdminTokenFilter("short"));
        assertThrows(IllegalArgumentException.class, () -> new AdminTokenFilter(TOKEN + " "));
    }
}
