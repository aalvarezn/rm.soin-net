package com.soin.sgrm.configuration;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import com.google.api.services.gmail.model.Message;
import com.google.auth.oauth2.UserCredentials;

import javax.mail.internet.MimeMessage;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;

import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.GmailScopes;
import javax.mail.internet.*;
import javax.mail.*;
//import com.google.auth.oauth2.UserCredentials;
import com.google.common.collect.Lists;
import com.soin.sgrm.utils.EnviromentConfig;

@Configuration
public class GmailConfig {

	private final EnviromentConfig envConfig = new EnviromentConfig();

	// Obtención de las credenciales desde las variables de entorno
	private final String clientId = envConfig.getEntry("gmailClientId"); // Debe estar en el contexto del Tomcat
	private final String clientSecret = envConfig.getEntry("gmailClientSecret"); // Debe estar en el contexto del Tomcat
	private final String refreshToken = envConfig.getEntry("gmailRefreshToken"); // Debe estar en el contexto del Tomcat

	@SuppressWarnings("unchecked")
	public String getAccessToken() {
		RestTemplate restTemplate = new RestTemplate();

	    // Crear los parámetros en formato x-www-form-urlencoded
	    MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
	    params.add("client_id", clientId);
	    params.add("client_secret", clientSecret);
	    params.add("refresh_token", refreshToken);
	    params.add("grant_type", "refresh_token");

	    // Crear la solicitud HTTP con el encabezado correcto
	    HttpHeaders headers = new HttpHeaders();
	    headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

	    HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

	    try {
	        ResponseEntity<Map> response = restTemplate.postForEntity(
	            "https://oauth2.googleapis.com/token", request, Map.class);

	        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
	            return (String) response.getBody().getOrDefault("access_token", "");
	        } else {
	            throw new RuntimeException("Error al obtener access_token: " + response.getStatusCode());
	        }
	    } catch (Exception e) {
	        throw new RuntimeException("Error en la solicitud de token: " + e.getMessage(), e);
	    }
	}

	/*
	 * 
	 * @SuppressWarnings("deprecation") public void sendEmail(String recipient,
	 * String subject, String body) throws Exception { String accessToken =
	 * getAccessToken(); // Obtener el token actualizado
	 * 
	 * // Configurar credenciales con el access_token GoogleCredential credential =
	 * new GoogleCredential().setAccessToken(accessToken);
	 * 
	 * // Crear servicio Gmail Gmail gmail = new Gmail.Builder(new
	 * com.google.api.client.http.javanet.NetHttpTransport(),
	 * com.google.api.client.json.jackson2.JacksonFactory.getDefaultInstance(),
	 * credential) .setApplicationName("MiApp") .build();
	 * 
	 * // Crear correo MimeMessage email = createEmail(recipient,
	 * "tu-email@gmail.com", subject, body); Message message =
	 * createMessageWithEmail(email);
	 * 
	 * // Enviar correo gmail.users().messages().send("me", message).execute();
	 * System.out.println("Correo enviado!"); }
	 * 
	 * private MimeMessage createEmail(String to, String from, String subject,
	 * String bodyText) throws Exception { Properties props = new Properties();
	 * Session session = Session.getDefaultInstance(props, null); MimeMessage email
	 * = new MimeMessage(session); email.setFrom(new InternetAddress(from));
	 * email.addRecipient(javax.mail.Message.RecipientType.TO, new
	 * InternetAddress(to)); email.setSubject(subject); email.setText(bodyText);
	 * return email; }
	 * 
	 * private static Message createMessageWithEmail(MimeMessage email) throws
	 * Exception { ByteArrayOutputStream buffer = new ByteArrayOutputStream();
	 * email.writeTo(buffer); byte[] bytes = buffer.toByteArray(); String
	 * encodedEmail = Base64.getUrlEncoder().encodeToString(bytes); Message message
	 * = new Message(); message.setRaw(encodedEmail); return message; }
	 * 
	 */
	// Método que configura la API de Gmail
	@Bean
	public Gmail gmailService() throws IOException, GeneralSecurityException {
		// Crea las credenciales del usuario usando OAuth
		UserCredentials credentials = UserCredentials.newBuilder().setClientId(clientId).setClientSecret(clientSecret)
				.setRefreshToken(refreshToken).build();
	    
		List<String> scopes = Lists.newArrayList(GmailScopes.GMAIL_SEND);
		;
		// Las credenciales se configuran con el scope necesario

		// Crea un HttpRequestInitializer para agregar el token de acceso en las
		// solicitudes
		HttpRequestInitializer requestInitializer = new HttpRequestInitializer() {
			@Override
			public void initialize(HttpRequest request) throws IOException {
				// Refresca el token si está expirado
				credentials.refreshIfExpired();
				// Establece el encabezado de autorización con el token de acceso
				request.setHeaders(new com.google.api.client.http.HttpHeaders()
						.setAuthorization("Bearer " + credentials.getAccessToken().getTokenValue()));
			}
		};

		Gmail gmail = new Gmail.Builder(GoogleNetHttpTransport.newTrustedTransport(), GsonFactory.getDefaultInstance(),
				requestInitializer).setApplicationName("SGRM").build();

		// gmail.users().messages().send("me", message).execute();
		// Configura Gmail API usando el HttpRequestInitializer
		return gmail;
	}

}
