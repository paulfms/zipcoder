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
  var filter = new RateLimitFilter(new ObjectMapper());
  for (int i = 0; i < 20; i++) assertEquals(200, request(filter,"192.0.2.1","/api/auth/login").getStatus());
  var limited = request(filter,"192.0.2.1","/api/auth/login");
  assertEquals(429, limited.getStatus());
  assertEquals("60", limited.getHeader("Retry-After"));
  assertTrue(limited.getContentAsString().contains("Muitas requisições"));
  assertEquals(200, request(filter,"192.0.2.2","/api/auth/login").getStatus());
  assertEquals(200, request(filter,"192.0.2.1","/api/auth/register").getStatus());
 }
 @Test void addressWritesShareTheCepLookupLimit() throws Exception {
  var filter = new RateLimitFilter(new ObjectMapper());
  for (int i = 0; i < 30; i++) assertEquals(200, request(filter, "192.0.2.3", "GET", "/api/cep/01001000").getStatus());
  for (int i = 0; i < 30; i++) assertEquals(200, request(filter, "192.0.2.3", "POST", "/api/addresses").getStatus());
  assertEquals(429, request(filter, "192.0.2.3", "PUT", "/api/addresses/12").getStatus());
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
