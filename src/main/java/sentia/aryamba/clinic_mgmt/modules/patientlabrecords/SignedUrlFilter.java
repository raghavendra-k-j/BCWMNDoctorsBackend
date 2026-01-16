package sentia.aryamba.clinic_mgmt.modules.patientlabrecords;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.time.Instant;
import java.util.HexFormat;

@Component
public class SignedUrlFilter extends OncePerRequestFilter {

    @Value("${signed-url.secret}")
    private String secret;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/files/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {

        String path = request.getRequestURI(); // /files/reportType/file.jpg

        String exp = request.getParameter("exp");
        String sig = request.getParameter("sig");

        if (exp == null || sig == null) {
            response.sendError(403, "Missing signature");
            return;
        }

        long expiry = Long.parseLong(exp);
        if (Instant.now().getEpochSecond() > expiry) {
            response.sendError(403, "Expired");
            return;
        }

        String data = path + ":" + expiry;
        String expectedSig = hmacSha256(data, secret);

        if (!expectedSig.equals(sig)) {
            response.sendError(403, "Invalid signature");
            return;
        }

        chain.doFilter(request, response);
    }

    private String hmacSha256(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes()));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}



/*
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
*/
