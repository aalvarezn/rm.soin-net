package com.soin.sgrm.service.cron;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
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

@Component
public class CronHuawei {
	@Autowired
	PButtonInfraService pbuttonInfraService;
	@Autowired
	PButtonInfralogService pbuttonInfralogService;
	@Scheduled(cron = "0 * * * * *") // Cada minuto
	public void executeTask() throws JsonMappingException, JsonProcessingException {
		
		Boolean validate = pbuttonInfraService.validateButtonsHuawei();
		/*
		String id_cuenta = "b7b7717355c742b28c5ffcad2e4ceba1";
		String function = "default:ValidarInstanciasInactivas:latest";
		String region = "la-north-2";
		String ak = "IDT0DQN8LBYZ6RPFOPUB";
		String sk = "uSgOOeDa6jF56m85wZNEPQUWES3ISCS4iWAvgJHc";
		  BasicCredentials credentials = new BasicCredentials()
	                .withAk(ak)
	                .withSk(sk);

		// Crear cliente de ECS
        EcsClient ecsClient = EcsClient.newBuilder()
                .withHttpConfig(HttpConfig.getDefaultHttpConfig())
                .withCredential(credentials)
                .withRegion(com.huaweicloud.sdk.ecs.v2.region.EcsRegion.valueOf(region))
                .build();

        // Crear solicitud para listar detalles del servidor
        ListServersDetailsRequest request = new ListServersDetailsRequest();
        ListServersDetailsResponse response = ecsClient.listServersDetails(request);
        response.getServers().forEach(server -> {
            System.out.println("ID: " + server.getId());
            System.out.println("Name: " + server.getName());
            System.out.println("Status: " + server.getStatus());
        });
        */
		if(validate) {
			List<PButtonInfra> listButtonHuaweii=pbuttonInfraService.getButtonsHuaweii();
			for(PButtonInfra buttonHuaweii: listButtonHuaweii){
				System.out.println("Ejecutando tarea programada: " + System.currentTimeMillis());
				String function="";
				String oldStatus=buttonHuaweii.getOldStatus();
				if(oldStatus.equals("1")) {
					function = "default:ValidarInstanciasActivas:latest";
					
					invokeFunction(function,buttonHuaweii);
				}if(oldStatus.equals("2")) {
					function = "default:ValidarInstanciasInactivas:latest";
					invokeFunction(function,buttonHuaweii);
				}
				
				
			}
			
			
			
			
		}
		
		

	}
	private void invokeFunction(String function,PButtonInfra buttonHuaweii) throws JsonMappingException, JsonProcessingException {
		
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
		String  body = jsonNode.get("body").asText();
		PButtonInfraFunction buttonAction = null;
		PButtonInfraLog  logButtonAction=new PButtonInfraLog();
		if (statusCode == 200) {
			if(buttonHuaweii.getOldStatus().equals("1")) {
				buttonHuaweii.setStatus("2");
				buttonAction=buttonHuaweii.getButtonOn();
				logButtonAction.setMessage(body);
			}if(buttonHuaweii.getOldStatus().equals("2")) {
				buttonHuaweii.setStatus("1");
				buttonAction=buttonHuaweii.getButtonOff();
				logButtonAction.setMessage(body);
			}
			pbuttonInfraService.update(buttonHuaweii);
		} else {
			if(buttonHuaweii.getOldStatus().equals("1")) {
				buttonAction=buttonHuaweii.getButtonOn();
				logButtonAction.setMessage("Se encuentra en proceso de encendido");
			}if(buttonHuaweii.getOldStatus().equals("2")) {
				buttonAction=buttonHuaweii.getButtonOff();
				logButtonAction.setMessage("Se encuentra en proceso de apagado");
			}
			buttonHuaweii.setTryAuth(buttonHuaweii.getTryAuth()+1);
			if(buttonHuaweii.getTryAuth()==3) {
				buttonHuaweii.setStatus("3");	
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
}
