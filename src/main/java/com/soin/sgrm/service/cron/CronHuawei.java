package com.soin.sgrm.service.cron;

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
import com.soin.sgrm.service.pos.PButtonInfraService;

@Component
public class CronHuawei {
	@Autowired
	PButtonInfraService pbuttonInfraService;
	
	@Scheduled(cron = "0 * * * * *") // Cada minuto
	public void executeTask() throws JsonMappingException, JsonProcessingException {
		
		Boolean validate = pbuttonInfraService.validateButtonsHuawei();
		if(validate) {
			List<PButtonInfra> listButtonHuaweii=pbuttonInfraService.getButtonsHuaweii();
			for(PButtonInfra buttonHuaweii: listButtonHuaweii){
				System.out.println("Ejecutando tarea programada: " + System.currentTimeMillis());
				String id_cuenta = buttonHuaweii.getIdAccount();
				String region = buttonHuaweii.getRegion();
				String ak = buttonHuaweii.getAccessKey();
				String sk = buttonHuaweii.getSecretKey();
				String function = "";
				String oldStatus="";
				if(oldStatus.equals("1")) {
					function = "default:ValidarInstanciasInactivas:latest";
					invokeFunction(id_cuenta,function,region,ak,sk,oldStatus);
				}if(oldStatus.equals("2")) {
					function = "default:ValidarInstanciasActivas:latest";
					invokeFunction(id_cuenta,function,region,ak,sk,oldStatus);
				}
				
				
			}
			
			
			
			
		}
		
		

	}
	private void invokeFunction(String id_cuenta,String function,String region,String ak, String sk,String oldStatus) throws JsonMappingException, JsonProcessingException {
		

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
		if (statusCode == 200) {
			
		} else {
			
		}
		
	}
}
