package br.com.cepapp;

import br.com.cepapp.security.RateLimitFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import static org.junit.jupiter.api.Assertions.*;

class RateLimitFilterTest {
 @Test void blocksAfterLimitAndSeparatesClientsAndEndpoints() throws Exception {
  var filter = new RateLimitFilter(new ObjectMapper(), false);
  for (int i = 0; i < 20; i++) assertEquals(200, request(filter,"192.0.2.1","/api/auth/login").getStatus());
  var limited = request(filter,"192.0.2.1","/api/auth/login");
  assertEquals(429, limited.getStatus());
  assertEquals("60", limited.getHeader("Retry-After"));
  assertTrue(limited.getContentAsString().contains("Muitas requisições"));
  assertEquals(200, request(filter,"192.0.2.2","/api/auth/login").getStatus());
  assertEquals(200, request(filter,"192.0.2.1","/api/auth/register").getStatus());
 }
 @Test void addressWritesShareTheCepLookupLimit() throws Exception {
  var filter = new RateLimitFilter(new ObjectMapper(), false);
  for (int i = 0; i < 30; i++) assertEquals(200, request(filter, "192.0.2.3", "GET", "/api/cep/01001000").getStatus());
  for (int i = 0; i < 30; i++) assertEquals(200, request(filter, "192.0.2.3", "POST", "/api/addresses").getStatus());
  assertEquals(429, request(filter, "192.0.2.3", "PUT", "/api/addresses/12").getStatus());
 }
 @Test void renderProxySeparatesClientsAndIgnoresUntrustedForwardedFor() throws Exception {
  var filter = new RateLimitFilter(new ObjectMapper(), true);
  for (int i = 0; i < 20; i++) assertEquals(200, proxied(filter, "198.51.100.1", "203.0.113." + i).getStatus());
  assertEquals(429, proxied(filter, "198.51.100.1", "203.0.113.99").getStatus());
  assertEquals(200, proxied(filter, "198.51.100.2", "203.0.113.99").getStatus());
 }
 @Test void ignoresProxyHeadersByDefaultAndFallsBackOnInvalidRenderHeader() throws Exception {
  var direct = new RateLimitFilter(new ObjectMapper(), false);
  for (int i = 0; i < 20; i++) assertEquals(200, proxied(direct, "198.51.100." + i, null).getStatus());
  assertEquals(429, proxied(direct, "198.51.100.25", null).getStatus());
  var trusted = new RateLimitFilter(new ObjectMapper(), true);
  for (int i = 0; i < 20; i++) assertEquals(200, proxied(trusted, "invalid.example", null).getStatus());
  assertEquals(429, proxied(trusted, "198.51.100.1, 198.51.100.2", null).getStatus());
 }
 private MockHttpServletResponse proxied(RateLimitFilter filter, String client, String forwardedFor) throws Exception {
  var req = new MockHttpServletRequest("POST", "/api/auth/login"); req.setRemoteAddr("192.0.2.10");
  req.addHeader("CF-Connecting-IP", client);
  if (forwardedFor != null) req.addHeader("X-Forwarded-For", forwardedFor);
  var res = new MockHttpServletResponse(); filter.doFilter(req, res, new MockFilterChain()); return res;
 }
 private MockHttpServletResponse request(RateLimitFilter filter, String ip, String method, String path) throws Exception {
  var req = new MockHttpServletRequest(method,path); req.setRemoteAddr(ip);
  var res = new MockHttpServletResponse(); filter.doFilter(req,res,new MockFilterChain()); return res;
 }
 private MockHttpServletResponse request(RateLimitFilter filter, String ip, String path) throws Exception {
  var req = new MockHttpServletRequest("POST",path); req.setRemoteAddr(ip);
  var res = new MockHttpServletResponse(); filter.doFilter(req,res,new MockFilterChain()); return res;
 }
}
