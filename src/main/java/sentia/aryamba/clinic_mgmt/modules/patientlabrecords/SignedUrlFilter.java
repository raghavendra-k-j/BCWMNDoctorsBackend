package sentia.aryamba.clinic_mgmt.modules.patientlabrecords;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Component;

import java.io.IOException;


@Component
public class SignedUrlFilter implements Filter {

    private static final String SECRET_KEY = "Secret@123";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String path = req.getRequestURI();

        // Apply ONLY for /files/**
        if (!path.startsWith("/files/")) {
            chain.doFilter(request, response);
            return;
        }

        String sig = req.getParameter("sig");
        String exp = req.getParameter("exp");

        if (sig == null || exp == null) {
            res.sendError(403, "Missing signature");
            return;
        }

        long expiry;
        try {
            expiry = Long.parseLong(exp);
        } catch (Exception e) {
            res.sendError(403, "Invalid expiry");
            return;
        }

        long now = System.currentTimeMillis() / 1000;
        if (now > expiry) {
            res.sendError(403, "Link expired");
            return;
        }

        // Signature calculation
        String data = path + exp + SECRET_KEY;
        String expectedSig = DigestUtils.sha256Hex(data);

        if (!expectedSig.equals(sig)) {
            res.sendError(403, "Invalid signature");
            return;
        }

        // ✅ Valid → allow file access
        chain.doFilter(request, response);
    }
}
