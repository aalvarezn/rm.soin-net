package com.soin.sgrm.controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gdata.data.appsforyourdomain.Login;
import com.huaweicloud.sdk.core.auth.BasicCredentials;
import com.huaweicloud.sdk.core.auth.ICredential;
import com.huaweicloud.sdk.core.http.HttpConfig;
import com.huaweicloud.sdk.functiongraph.v2.FunctionGraphClient;
import com.huaweicloud.sdk.functiongraph.v2.model.InvokeFunctionRequest;
import com.huaweicloud.sdk.functiongraph.v2.model.InvokeFunctionResponse;
import com.huaweicloud.sdk.functiongraph.v2.region.FunctionGraphRegion;
import com.soin.sgrm.exception.Sentry;
import com.soin.sgrm.model.RequestRM_P1_R4;
import com.soin.sgrm.model.pos.PButtonInfra;
import com.soin.sgrm.model.pos.PButtonInfraFunction;
import com.soin.sgrm.model.pos.PButtonInfraLog;
import com.soin.sgrm.model.pos.PRequestRM_P1_R4;
import com.soin.sgrm.model.pos.PSystem;
import com.soin.sgrm.model.pos.PSystemUser;
import com.soin.sgrm.model.pos.PUser;
import com.soin.sgrm.response.JsonSheet;
import com.soin.sgrm.service.pos.PButtonInfraFunctionService;
import com.soin.sgrm.service.pos.PButtonInfraService;
import com.soin.sgrm.service.pos.PButtonInfralogService;
import com.soin.sgrm.service.pos.PSystemService;
import com.soin.sgrm.utils.EnviromentConfig;
import com.soin.sgrm.utils.JsonResponse;
import com.soin.sgrm.utils.MyLevel;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.lambda.LambdaClient;
import software.amazon.awssdk.services.lambda.model.InvokeRequest;
import software.amazon.awssdk.services.lambda.model.InvokeResponse;

@Controller
@RequestMapping(value = "/buttonInfra")
public class ButtonInfraController extends BaseController {

	@Autowired
	PSystemService psystemService;

	@Autowired
	PButtonInfraService pbuttonInfraService;

	@Autowired
	PButtonInfraFunctionService pbuttonFunctionInfraService;

	@Autowired
	PButtonInfralogService pbuttonInfralogService;
	@Autowired
	private Environment env;
	private final Environment environment;

	@Autowired
	public ButtonInfraController(Environment environment) {
		this.environment = environment;
	}

	public String profileActive() {
		String[] activeProfiles = environment.getActiveProfiles();
		for (String profile : activeProfiles) {
			return profile;
		}
		return "";
	}

	public static final Logger logger = Logger.getLogger(RFCController.class);

	@RequestMapping(value = "/", method = RequestMethod.GET)
	public String index(HttpServletRequest request, Locale locale, Model model, HttpSession session,
			RedirectAttributes redirectAttributes) {
		try {
			List<PSystemUser> systems = psystemService.listProjectsall(getUserLogin().getId());
			List<Integer> idsSystem = new ArrayList<>();
			for (PSystemUser system : systems) {
				idsSystem.add(system.getId());
			}
			List<PButtonInfra> buttons = pbuttonInfraService.listOrderBySystem(idsSystem);
			model.addAttribute("buttons", buttons);
		} catch (Exception e) {
			Sentry.capture(e, "buttonInfra");
			e.printStackTrace();
		}
		return "/buttons/buttonInfra";
	}

	@SuppressWarnings("rawtypes")
	@RequestMapping(value = { "/list" }, method = RequestMethod.GET)
	public @ResponseBody JsonSheet list(HttpServletRequest request, Locale locale, Model model) {

		try {

			Integer sEcho = Integer.parseInt(request.getParameter("sEcho"));
			Integer iDisplayStart = Integer.parseInt(request.getParameter("iDisplayStart"));
			Integer iDisplayLength = Integer.parseInt(request.getParameter("iDisplayLength"));
			String sSearch = request.getParameter("sSearch");
			Integer systemId;
			if (request.getParameter("systemId").equals("")) {
				systemId = 0;
			} else {
				systemId = Integer.parseInt(request.getParameter("systemId"));
			}

			String dateRange = request.getParameter("dateRange");
			JsonSheet<?> buttons = new JsonSheet<>();
			List<PSystemUser> systems = psystemService.listProjectsall(getUserLogin().getId());
			buttons = pbuttonInfraService.findAllButton(sEcho, iDisplayStart, iDisplayLength, sSearch, dateRange,
					systemId, systems);
			return buttons;

		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	@RequestMapping(value = "/verifyButton/{id}", method = RequestMethod.GET)
	public @ResponseBody Object verifyButton(@PathVariable Long id, HttpServletRequest request, Locale locale,
			Model model, HttpSession session) {
		JsonResponse res = new JsonResponse();

		PButtonInfra button = pbuttonInfraService.findById(id);

		return button;
	}

	@RequestMapping(value = "/action/{id}", method = RequestMethod.GET)
	public @ResponseBody JsonResponse actionButton(@PathVariable Long id, HttpServletRequest request, Locale locale,
			Model model, HttpSession session) {
		JsonResponse res = new JsonResponse();
		try {

			PButtonInfraFunction buttonAction = null;
			PButtonInfra button = pbuttonInfraService.findById(id);

			if (button.getStatus().equals("1") || button.getStatus().equals("0")) {
				buttonAction = button.getButtonOn();
			} else if (button.getStatus().equals("2")) {
				buttonAction = button.getButtonOff();
			} else {

				if (button.getStatus().equals("3")) {
					res.setException("Se encuentra en proceso");
					res.setStatus("exception");
				} else if (button.getStatus().equals("-1")) {
					res.setStatus("fail");
					res.setException("Se encuentra en error porfavor comunicarse con RM");
				}
				return res;
			}
			/*
			 * 
			 */
			PButtonInfraLog logButtonAction = new PButtonInfraLog();
			logButtonAction.setButtonAction(buttonAction);
			logButtonAction.setUserName(getUserLogin().getFullName());
			logButtonAction.setName(buttonAction.getDescription());
			logButtonAction.setPbutton(button);
			logButtonAction.setUpdateDate(Timestamp.from(Instant.now()));
			String id_cuenta = button.getIdAccount();
			String function = buttonAction.getFunction();
			String region = button.getRegion();
			String ak = button.getAccessKey();
			String sk = button.getSecretKey();
			Boolean validateStatus = false;
			if (button.getType().equals("HUAWEI")) {

				// Invocacion si es Huaweii
				if (button.getStatus().equals("1")) {
					function = button.getFunctionVerificationOn();
					validateStatus = invokeFunction(function, button);
					function = button.getButtonOn().getFunction();
				} else if (button.getStatus().equals("2")) {
					function = button.getFunctionVerificationOff();
					validateStatus = invokeFunction(function, button);
					function = button.getButtonOff().getFunction();
				}
				if (!validateStatus) {
					ICredential auth = new BasicCredentials().withAk(ak).withSk(sk);

					FunctionGraphClient client = FunctionGraphClient.newBuilder().withCredential(auth)
							.withRegion(FunctionGraphRegion.valueOf(region)).build();
					InvokeFunctionRequest request2 = new InvokeFunctionRequest();
					Map<String, Object> listbodyInvokeFunctionRequestBody = new HashMap<>();

					request2.withBody(listbodyInvokeFunctionRequestBody);
					request2.withFunctionUrn("urn:fss:" + region + ":" + id_cuenta + ":function:" + function);
					request2.withXCffLogType("tail");
					request2.withXCFFRequestVersion("v1");

					InvokeFunctionResponse response = client.invokeFunction(request2);
					button.setOldStatus(button.getStatus());
					int statusCode = Integer.parseInt(response.getStatus().toString());
					button.setTryAuth(0);
					if (statusCode == 200) {
						button.setStatus("3");
						pbuttonInfraService.update(button);
					} else {
						button.setStatus("-1");
						pbuttonInfraService.update(button);
					}
					String body = "Se ejecuto correctamente el proceso";
					logButtonAction.setMessage(body);
					pbuttonInfralogService.save(logButtonAction);
					res.setStatus("success");
					res.setData(body);

				} else {
					String body = "";
					if (button.getStatus().equals("1")) {
						body = "Ya se encuentra apagado";
						res.setException("Ya se encuentra apagado");
					} else {
						body = "Ya se encuentra encendido";
						res.setException("Ya se encuentra encendido");
					}
					logButtonAction.setMessage(body);
					pbuttonInfralogService.save(logButtonAction);
					res.setStatus("exception");
					res.setData(body);
				}

			} else if (button.getType().equals("AWS")) {
				// Creacion aws
				// Convertir el mapa en un String JSON
				Map<String, String> payloadMap = new HashMap<>();
				if (button.getName().equals("PRUEBA AWS")) {
					payloadMap.put("user", getUserLogin().getFullName());
				} else {
					payloadMap.put("user_name", getUserLogin().getFullName());
					payloadMap.put("action_id", buttonAction.getFunction());
					payloadMap.put("tipo_accion", "0");
					try {
						validateStatus = invokeFunctionAWS(payloadMap, region, button);
					} catch (Exception e) {
						String body = "Ocurrio un error al llamar la funcion de verificacion comunicarse con RM";
						res.setStatus("error");
						res.setData(body);
						return res;
					}

				}
				if (!validateStatus) {
					payloadMap.put("user_name", getUserLogin().getFullName());
					payloadMap.put("action_id", buttonAction.getFunction());
					payloadMap.put("tipo_accion", "1");
					ObjectMapper objectMapper = new ObjectMapper();
					String payload = objectMapper.writeValueAsString(payloadMap);

					// Convertir el String a SdkBytes
					SdkBytes payloadBytes = SdkBytes.fromString(payload, StandardCharsets.UTF_8);
					AwsBasicCredentials awsCreds = AwsBasicCredentials.create("AKIAQGEPW2VULPXV7Q7A",
							"1dogiHAmKP8Y35yYQl/OdUQb5dqxo95vRTwkflej");
					LambdaClient lambdaClient;
					// Crear el cliente Lambda con las credenciales y región
					lambdaClient = LambdaClient.builder()
							.credentialsProvider(StaticCredentialsProvider.create(awsCreds)).region(Region.of(region)) // Especificar
																														// la
																														// región
																														// si
																														// es
																														// necesario
							.build();
					InvokeRequest invokeRequest = InvokeRequest.builder().functionName("bot-Genius-Ops")
							.payload(payloadBytes).invocationType("RequestResponse") // Similar a InvocationType en
																						// Python
							.build();

					// Invocar la función Lambda
					InvokeResponse invokeResponse = lambdaClient.invoke(invokeRequest);

					// Obtener la respuesta en formato String
					String responsePayload = invokeResponse.payload().asUtf8String();
					ObjectMapper mapper = new ObjectMapper();
					JsonNode jsonNode = mapper.readTree(responsePayload);
					int statusCode = jsonNode.get("statusCode").asInt();
					button.setOldStatus(button.getStatus());
					if (statusCode == 200) {
						button.setStatus("3");
					} else {
						button.setStatus("-1");
					}
					String body = "Se esta procesando";
					logButtonAction.setMessage(body);
					pbuttonInfralogService.save(logButtonAction);
					res.setStatus("success");
					res.setData(body);
					pbuttonInfraService.update(button);
				} else {
					if (button.getButtonOn().getFunction().equals(payloadMap.get("action_id"))) {
						String body = "Ya se encuentra encendido";
						button.setStatus("2");
						res.setStatus("exception");
						res.setData(body);
						logButtonAction.setMessage(body);
						logButtonAction.setMessage(body);
						pbuttonInfralogService.save(logButtonAction);
					} else {
						String body = "Ya se encuentra apagado";
						button.setStatus("1");
						res.setStatus("exception");
						res.setData(body);
						logButtonAction.setMessage(body);
						pbuttonInfralogService.save(logButtonAction);
					}
					pbuttonInfraService.update(button);
					return res;

				}

			} else {
				// Invocacion si es OCI
				if (button.getStatus().equals("1")) {
					function = button.getButtonOn().getFunction();
					validateStatus = invokeFunctionOCI(function, button, true);
					function = button.getButtonOn().getFunction();
				} else if (button.getStatus().equals("2")) {
					function = button.getButtonOff().getFunction();
					validateStatus = invokeFunctionOCI(function, button, true);
					function = button.getButtonOff().getFunction();
				}
				if (!validateStatus) {
					validateStatus = invokeFunctionOCI(function, button, false);

					button.setOldStatus(button.getStatus());
					
					button.setTryAuth(0);
					if (validateStatus) {
						button.setStatus("3");
						pbuttonInfraService.update(button);
					} else {
						button.setStatus("-1");
						pbuttonInfraService.update(button);
					}
					String body = "Se ejecuto correctamente el proceso";
					logButtonAction.setMessage(body);
					pbuttonInfralogService.save(logButtonAction);
					res.setStatus("success");
					res.setData(body);

				} else {
					String body = "";
					if (button.getStatus().equals("2")) {
						body = "Ya se encuentra apagado";
						res.setException("Ya se encuentra apagado");
						button.setStatus("1");
					} else {
						body = "Ya se encuentra encendido";
						res.setException("Ya se encuentra encendido");
						button.setStatus("2");
					}
					logButtonAction.setMessage(body);
					pbuttonInfralogService.save(logButtonAction);
					pbuttonInfraService.update(button);
					res.setStatus("exception");
					res.setData(body);
				}
			}

			return res;

		} catch (Exception e) {
			Sentry.capture(e, "buttonAction");
			res.setStatus("exception");
			res.setException("Error al procesar consulta: " + e.toString());
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = { "/listButtons/{id}" }, method = RequestMethod.GET)
	public @ResponseBody JsonSheet<?> listButtons(@PathVariable Long id, Locale locale, Model model) {

		try {
			JsonSheet<PButtonInfraFunction> listButtons = new JsonSheet<>();
			listButtons.setData(pbuttonFunctionInfraService.listButtons(id));
			return listButtons;
		} catch (Exception e) {
			Sentry.capture(e, "listButtons");

			e.printStackTrace();
		}

		return null;
	}

	private boolean invokeFunctionAWS(Map<String, String> payloadMap, String region, PButtonInfra button)
			throws JsonMappingException, JsonProcessingException {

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
		String result = jsonNode.get("result").toString();
		if (statusCode == 200) {
			if (button.getButtonOn().getFunction().equals(payloadMap.get("action_id"))) {
				return true;
			} else {
				return true;
			}

		}
		if (statusCode == 599) {
			return false;
		} else {
			throw new RuntimeException(
					"Error: El código de estado es diferente de 200. Código recibido: " + statusCode);
		}

	}

	@SuppressWarnings("unlikely-arg-type")
	private boolean invokeFunctionOCI(String action, PButtonInfra button, Boolean isVerification)
			throws IOException, InterruptedException {

		String profile = "DEFAULT"; // perfil opcional
		String instanceId = button.getOciId(); // OCID de la instancia

		String pythonScriptsPath = env.getProperty("fileStore.pythonscripts");
		System.out.println("RUTA Python:\n" + pythonScriptsPath);
		// String scriptName = action.equalsIgnoreCase("encender") ?
		// "encender_infra_oci.py" : "apagar_infra_oci.py";
		String scriptPath = pythonScriptsPath + "apagar_infra_oci.py";
		System.out.println("RUTA Completa Python:\n" + scriptPath);
		// Armar el comando con argumentos
		ProcessBuilder processBuilder = null;
		if (isVerification) {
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

		} else {
			if (button.getTypeOci().equals("COMPUTE")) {
				if (action.equals("APAGAR")) {
					// Armar el comando con argumentos
					processBuilder = new ProcessBuilder("python3", scriptPath, "-s", "-p", profile, "-compute", "-a",
							button.getButtonOff().getFunction(), "-i", instanceId);
				} else {
					processBuilder = new ProcessBuilder("python3", scriptPath, "-s", "-p", profile, "-compute", "-a",
							button.getButtonOn().getFunction(), "-i", instanceId);
				}
			} else if (button.getTypeOci().equals("POOL")) {
				if (action.equals("APAGAR")) {
					// Armar el comando con argumentos
					processBuilder = new ProcessBuilder("python3", scriptPath, profile, "--instance_pool",
							"--pool-size", button.getButtonOff().getFunction(), "--pool_id", instanceId);
				} else {
					processBuilder = new ProcessBuilder("python3", scriptPath, profile, "--instance_pool",
							"--pool-size", button.getButtonOn().getFunction(), "--pool_id", instanceId);
				}
			} else if (button.getTypeOci().equals("NODE")) {
				if (action.equals("APAGAR")) {
					processBuilder = new ProcessBuilder("python3", scriptPath, "-p", profile, "--db_node",
							"--db_node_action", button.getButtonOff().getFunction(), "--db_node_id", instanceId);
				} else {
					processBuilder = new ProcessBuilder("python3", scriptPath, "-p", profile, "--db_node",
							"--db_node_action", button.getButtonOn().getFunction(), "--db_node_id", instanceId);
				}
			}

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

		int exitCode = process.waitFor();
		System.out.println("Salida Python:\n" + output);
		System.out.println("Accion \n" + action);
		System.out.println(action.equals("ENCENDER"));
		System.out.println("VERIFICACION"+ isVerification);
		System.out.println(output.equals("STOPPED"));
		String outputClean=output.toString().replaceAll("[\\n]","");
		System.out.println(outputClean.equals("STOPPED"));
		if (isVerification) {
			if (action.equals("ENCENDER")) {
				if (outputClean.equals("RUNNING")) {
					return true;
				} else {
					return false;
				}
			} else {
				if (outputClean.equals("STOPPED")) {
					return true;
				} else {
					return false;
				}
			}
		} else {
			if (action.equals("ENCENDER")) {
				if (outputClean.equals("STARTING")) {
					return true;
				} else {
					return false;
				}
			} else {
				if (outputClean.equals("STOPPING")) {
					return true;
				} else {
					return false;
				}
			}
		}

		
	}

	private boolean invokeFunction(String function, PButtonInfra buttonHuaweii)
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
		if (statusCode == 200) {
			if (buttonHuaweii.getStatus().equals("1")) {
				buttonHuaweii.setStatus("2");
			} else {
				buttonHuaweii.setStatus("1");
			}
			pbuttonInfraService.update(buttonHuaweii);
			return true;
		} else {
			return false;
		}

	}
}