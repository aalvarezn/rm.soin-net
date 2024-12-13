package com.soin.sgrm.service.cron;

import java.util.HashMap;
import java.util.Map;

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

@Component
public class CronHuawei {
	@Scheduled(cron = "0 * * * * *") // Cada minuto
	public void executeTask() throws JsonMappingException, JsonProcessingException {
		
		System.out.println("Ejecutando tarea programada: " + System.currentTimeMillis());
		String id_cuenta = "b7b7717355c742b28c5ffcad2e4ceba1";
		String function = "default:ValidarInstanciasInactivas:latest";
		String region = "la-north-2";
		String ak = "IDT0DQN8LBYZ6RPFOPUB";
		String sk = "uSgOOeDa6jF56m85wZNEPQUWES3ISCS4iWAvgJHc";
		invokeFunction(id_cuenta,function,region,ak,sk);
		

	}
	private void invokeFunction(String id_cuenta,String function,String region,String ak, String sk) throws JsonMappingException, JsonProcessingException {
		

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
		if (statusCode == 200) {

		} else {

		}
		String body = jsonNode.get("body").asText();
	}
}
