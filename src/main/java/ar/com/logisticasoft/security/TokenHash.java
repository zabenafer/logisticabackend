package ar.com.logisticasoft.security;

public class TokenHash {
	private TokenHash() {}
	
	public static String sha256(String value) {
	    try {
	      var md = java.security.MessageDigest.getInstance("SHA-256");
	      byte[] digest = md.digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
	      var sb = new StringBuilder();
	      for (byte b : digest) sb.append(String.format("%02x", b));
	      return sb.toString();
	    } catch (Exception e) { throw new RuntimeException(e); }
	}
}
