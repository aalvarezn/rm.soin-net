package com.soin.sgrm.service.cron;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.huaweicloud.sdk.core.auth.BasicCredentials;
import com.huaweicloud.sdk.core.auth.ICredential;
import com.huaweicloud.sdk.core.http.HttpConfig;
import com.huaweicloud.sdk.functiongraph.v2.FunctionGraphClient;
import com.huaweicloud.sdk.functiongraph.v2.model.InvokeFunctionRequest;
import com.huaweicloud.sdk.functiongraph.v2.model.InvokeFunctionResponse;
import com.huaweicloud.sdk.functiongraph.v2.region.FunctionGraphRegion;
import com.soin.sgrm.model.pos.PButtonInfra;
import com.soin.sgrm.model.pos.PButtonInfraFunction;
import com.soin.sgrm.model.pos.PButtonInfraLog;
import com.soin.sgrm.service.pos.PButtonInfraService;
import com.soin.sgrm.service.pos.PButtonInfralogService;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.lambda.LambdaClient;
import software.amazon.awssdk.services.lambda.model.InvokeRequest;
import software.amazon.awssdk.services.lambda.model.InvokeResponse;

@Component
public class CronHuawei {
	@Autowired
	PButtonInfraService pbuttonInfraService;
	@Autowired
	PButtonInfralogService pbuttonInfralogService;
	@Autowired
	private Environment env;
	@Scheduled(cron = "0 * * * * *") // Cada minuto
	public void executeTask() throws JsonMappingException, JsonProcessingException {

		Boolean validate = pbuttonInfraService.validateButtonsHuawei();
		/*
		 * String id_cuenta = "b7b7717355c742b28c5ffcad2e4ceba1"; String function =
		 * "default:ValidarInstanciasInactivas:latest"; String region = "la-north-2";
		 * String ak = "IDT0DQN8LBYZ6RPFOPUB"; String sk =
		 * "uSgOOeDa6jF56m85wZNEPQUWES3ISCS4iWAvgJHc"; BasicCredentials credentials =
		 * new BasicCredentials() .withAk(ak) .withSk(sk);
		 * 
		 * // Crear cliente de ECS EcsClient ecsClient = EcsClient.newBuilder()
		 * .withHttpConfig(HttpConfig.getDefaultHttpConfig())
		 * .withCredential(credentials)
		 * .withRegion(com.huaweicloud.sdk.ecs.v2.region.EcsRegion.valueOf(region))
		 * .build();
		 * 
		 * // Crear solicitud para listar detalles del servidor
		 * ListServersDetailsRequest request = new ListServersDetailsRequest();
		 * ListServersDetailsResponse response = ecsClient.listServersDetails(request);
		 * response.getServers().forEach(server -> { System.out.println("ID: " +
		 * server.getId()); System.out.println("Name: " + server.getName());
		 * System.out.println("Status: " + server.getStatus()); });
		 */
		if (validate) {
			List<PButtonInfra> listButtonHuaweii = pbuttonInfraService.getButtonsHuaweii();
			for (PButtonInfra buttonHuaweii : listButtonHuaweii) {
				if (buttonHuaweii.getType().equalsIgnoreCase("AWS")) {

					invokeFunctionAWS(buttonHuaweii);
				}else if(buttonHuaweii.getType().equalsIgnoreCase("OCI")) {
					System.out.println("Ejecutando tarea programada: " + System.currentTimeMillis());
					String function = "";
					String oldStatus = buttonHuaweii.getOldStatus();
					if (oldStatus.equals("1")) {
						function = buttonHuaweii.getFunctionVerificationOn();

						invokeFunctionOCI(function, buttonHuaweii);
					}
					if (oldStatus.equals("2")) {
						function = buttonHuaweii.getFunctionVerificationOff();
						invokeFunctionOCI(function, buttonHuaweii);
					}
				}else {

					System.out.println("Ejecutando tarea programada: " + System.currentTimeMillis());
					String function = "";
					String oldStatus = buttonHuaweii.getOldStatus();
					if (oldStatus.equals("1")) {
						function = buttonHuaweii.getFunctionVerificationOn();

						invokeFunction(function, buttonHuaweii);
					}
					if (oldStatus.equals("2")) {
						function = buttonHuaweii.getFunctionVerificationOff();
						invokeFunction(function, buttonHuaweii);
					}
				}
			}
		}
	}

	private void invokeFunction(String function, PButtonInfra buttonHuaweii)
			throws JsonMappingException, JsonProcessingException {

		String id_cuenta = buttonHuaweii.getIdAccount();

		String region = buttonHuaweii.getRegion();
		String ak = buttonHuaweii.getAccessKey();
		String sk = buttonHuaweii.getSecretKey();
		ICredential auth = new BasicCredentials().withAk(ak).withSk(sk);

		HttpConfig httpConfig = HttpConfig.getDefaultHttpConfig().withConnectionTimeout(300000) // 5 minutos para
																								// conexión
				.withReadTimeout(300000);
		FunctionGraphClient client = FunctionGraphClient.newBuilder().withCredential(auth).withHttpConfig(httpConfig)
				.withRegion(FunctionGraphRegion.valueOf(region)).build();
		InvokeFunctionRequest request2 = new InvokeFunctionRequest();
		Map<String, Object> listbodyInvokeFunctionRequestBody = new HashMap<>();

		request2.withBody(listbodyInvokeFunctionRequestBody);
		request2.withFunctionUrn("urn:fss:" + region + ":" + id_cuenta + ":function:" + function);
		request2.withXCffLogType("tail");
		request2.withXCFFRequestVersion("v1");

		InvokeFunctionResponse response = client.invokeFunction(request2);
		ObjectMapper mapper = new ObjectMapper();
		JsonNode jsonNode = mapper.readTree(response.getResult());
		int statusCode = jsonNode.get("statusCode").asInt();
		String body = jsonNode.get("body").asText();
		PButtonInfraFunction buttonAction = null;
		PButtonInfraLog logButtonAction = new PButtonInfraLog();
		if (statusCode == 200) {
			if (buttonHuaweii.getOldStatus().equals("1")) {
				buttonHuaweii.setStatus("2");
				buttonAction = buttonHuaweii.getButtonOn();
				logButtonAction.setMessage(body);
			}
			if (buttonHuaweii.getOldStatus().equals("2")) {
				buttonHuaweii.setStatus("1");
				buttonAction = buttonHuaweii.getButtonOff();
				logButtonAction.setMessage(body);
			}
			pbuttonInfraService.update(buttonHuaweii);
		} else {
			if (buttonHuaweii.getOldStatus().equals("1")) {
				buttonAction = buttonHuaweii.getButtonOn();
				logButtonAction.setMessage("Se encuentra en proceso de encendido");
			}
			if (buttonHuaweii.getOldStatus().equals("2")) {
				buttonAction = buttonHuaweii.getButtonOff();
				logButtonAction.setMessage("Se encuentra en proceso de apagado");
			}
			buttonHuaweii.setTryAuth(buttonHuaweii.getTryAuth() + 1);
			if (buttonHuaweii.getTryAuth() > 5) {
				buttonHuaweii.setStatus("-1");
				logButtonAction.setMessage("Ocurrio un error");
			}

			pbuttonInfraService.update(buttonHuaweii);
		}

		logButtonAction.setButtonAction(buttonAction);
		logButtonAction.setUpdateDate(Timestamp.from(Instant.now()));
		logButtonAction.setName(buttonAction.getDescription());
		logButtonAction.setUserName("CONSOLA HUAWEI");
		logButtonAction.setPbutton(buttonHuaweii);
		pbuttonInfralogService.save(logButtonAction);
	}
	
	private void invokeFunctionOCI(String function, PButtonInfra button)
			throws JsonMappingException, JsonProcessingException {

		
		
	
		PButtonInfraFunction buttonAction = null;
		PButtonInfraLog logButtonAction = new PButtonInfraLog();
		String profile = "DEFAULT"; // perfil opcional
		String instanceId = button.getOciId(); // OCID de la instancia

		String pythonScriptsPath = env.getProperty("fileStore.pythonscripts");
		// String scriptName = action.equalsIgnoreCase("encender") ?
		// "encender_infra_oci.py" : "apagar_infra_oci.py";
		String scriptPath = pythonScriptsPath + "apagar_infra_oci.py";
		ProcessBuilder processBuilder = null;
		if (button.getTypeOci().equals("COMPUTE")) {
			// Armar el comando con argumentos
			processBuilder = new ProcessBuilder("python3", scriptPath, "-s", "-p", profile, "-i", instanceId);

		} else if (button.getTypeOci().equals("POOL")) {

			// Armar el comando con argumentos
			processBuilder = new ProcessBuilder("python3", scriptPath, profile, "--instance_pool", "--pool_state",
					"--pool_id", instanceId);

		} else if (button.getTypeOci().equals("NODE")) {

			// Armar el comando con argumentos
			processBuilder = new ProcessBuilder("python3", scriptPath, "-p", profile, "--db_node",
					"--db_node_action", "--db_node_state", "--db_node_id", instanceId);
		}
		
		// Configurar la variable de entorno PYTHONWARNINGS
		Map<String, String> env = processBuilder.environment();
		env.put("PYTHONWARNINGS", "ignore");

		processBuilder.redirectErrorStream(true);

		Process process = processBuilder.start();

		// Leer la salida del script
		StringBuilder output = new StringBuilder();
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
			String line;
			while ((line = reader.readLine()) != null) {
				output.append(line).append("\n");
			}
		}
		if (button.getOldStatus().equals("1")) {
			buttonAction = button.getButtonOn();
			logButtonAction.setMessage("Se encuentra en proceso de encendido");
		}
		if (button.getOldStatus().equals("2")) {
			buttonAction = button.getButtonOff();
			logButtonAction.setMessage("Se encuentra en proceso de apagado");
		}
		
		
		if (function.equals("ENCENDER")) {
			if (output.equals("RUNNING")) {
				button.setStatus("2");
				buttonAction = button.getButtonOn();
				logButtonAction.setMessage("Se encendio correctamente");
			} else {
				buttonAction = button.getButtonOn();
				logButtonAction.setMessage("Se encuentra en proceso de encendido");
				button.setTryAuth(button.getTryAuth() + 1);
				if (button.getTryAuth() > 5) {
					button.setStatus("-1");
					logButtonAction.setMessage("Ocurrio un error");
				}

				pbuttonInfraService.update(button);
			}
		} else {
			if (output.equals("STOPPED")) {
				button.setStatus("1");
				buttonAction = button.getButtonOff();
				logButtonAction.setMessage("Se apago correctamente");
			} else {
				buttonAction = button.getButtonOn();
				logButtonAction.setMessage("Se encuentra en proceso de encendido");
				button.setTryAuth(button.getTryAuth() + 1);
				if (button.getTryAuth() > 5) {
					button.setStatus("-1");
					logButtonAction.setMessage("Ocurrio un error");
				}

				pbuttonInfraService.update(button);
			}
		}
		
	   logButtonAction.setButtonAction(buttonAction);
		logButtonAction.setUpdateDate(Timestamp.from(Instant.now()));
		logButtonAction.setName(buttonAction.getDescription());
		logButtonAction.setUserName("CONSOLA OCI");
		logButtonAction.setPbutton(button);
		pbuttonInfralogService.save(logButtonAction);
	}

	private void invokeFunctionAWS(PButtonInfra button) throws JsonMappingException, JsonProcessingException {
		Map<String, String> payloadMap = new HashMap<>();
		payloadMap.put("user_name", "Admin");
		String region = button.getRegion();
		String typeAction="";
		if (button.getOldStatus().equals("1")) {
			payloadMap.put("action_id", button.getButtonOn().getFunction());
		}
		if (button.getOldStatus().equals("2")) {
			payloadMap.put("action_id", button.getButtonOff().getFunction());
		}
		
		payloadMap.put("tipo_accion", "0");
		ObjectMapper objectMapper = new ObjectMapper();
		String payload = objectMapper.writeValueAsString(payloadMap);

		// Convertir el String a SdkBytes
		SdkBytes payloadBytes = SdkBytes.fromString(payload, StandardCharsets.UTF_8);
		AwsBasicCredentials awsCreds = AwsBasicCredentials.create("AKIAQGEPW2VULPXV7Q7A",
				"1dogiHAmKP8Y35yYQl/OdUQb5dqxo95vRTwkflej");
		LambdaClient lambdaClient;
		// Crear el cliente Lambda con las credenciales y región
		lambdaClient = LambdaClient.builder().credentialsProvider(StaticCredentialsProvider.create(awsCreds))
				.region(Region.of(region)) // Especificar la región si es necesario
				.build();
		InvokeRequest invokeRequest = InvokeRequest.builder().functionName("bot-Genius-Ops").payload(payloadBytes)
				.invocationType("RequestResponse") // Similar a InvocationType en Python
				.build();

		// Invocar la función Lambda
		InvokeResponse invokeResponse = lambdaClient.invoke(invokeRequest);

		// Obtener la respuesta en formato String
		String responsePayload = invokeResponse.payload().asUtf8String();
		ObjectMapper mapper = new ObjectMapper();
		JsonNode jsonNode = mapper.readTree(responsePayload);
		int statusCode = jsonNode.get("statusCode").asInt();
		PButtonInfraFunction buttonAction = null;
		PButtonInfraLog logButtonAction = new PButtonInfraLog();
		String result = jsonNode.get("result").toString();
		if (statusCode == 200) {
			if (button.getOldStatus().equals("1")) {
				button.setStatus("2");
				buttonAction = button.getButtonOn();
				logButtonAction.setMessage(result);
				buttonAction = button.getButtonOff();
				logButtonAction.setMessage(result);
				pbuttonInfraService.update(button);
			}
			if (button.getOldStatus().equals("2")) {
				button.setStatus("1");
				buttonAction = button.getButtonOff();
				logButtonAction.setMessage(result);
				buttonAction = button.getButtonOn();
				logButtonAction.setMessage(result);
				pbuttonInfraService.update(button);
			}
		} else if (statusCode == 599) {
			if (button.getButtonOn().getFunction().equals(payloadMap.get("action_id"))) {

				buttonAction = button.getButtonOn();
				logButtonAction.setMessage("Se encuentra en proceso de encendido");
				button.setTryAuth(button.getTryAuth() + 1);

			} else {

				buttonAction = button.getButtonOn();
				logButtonAction.setMessage("Se encuentra en proceso de encendido");
				button.setTryAuth(button.getTryAuth() + 1);

			}
		} else {
			throw new RuntimeException(
					"Error: El código de estado es diferente de 200. Código recibido: " + statusCode);
		}
		logButtonAction.setButtonAction(buttonAction);
		logButtonAction.setUpdateDate(Timestamp.from(Instant.now()));
		logButtonAction.setName(buttonAction.getDescription());
		logButtonAction.setUserName("CONSOLA AWS");
		logButtonAction.setPbutton(button);
		pbuttonInfralogService.save(logButtonAction);
	}
}
