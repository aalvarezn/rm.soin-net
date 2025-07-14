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
import com.huaweicloud.sdk.core.auth.BasicCredentials;
import com.huaweicloud.sdk.core.auth.ICredential;
import com.huaweicloud.sdk.core.http.HttpConfig;
import com.huaweicloud.sdk.functiongraph.v2.FunctionGraphClient;
import com.huaweicloud.sdk.functiongraph.v2.model.InvokeFunctionRequest;
import com.huaweicloud.sdk.functiongraph.v2.model.InvokeFunctionResponse;
import com.huaweicloud.sdk.functiongraph.v2.region.FunctionGraphRegion;
import com.soin.sgrm.dao.pos.PUserInfoDao;
import com.soin.sgrm.exception.Sentry;
import com.soin.sgrm.model.pos.PBaseSession;
import com.soin.sgrm.model.pos.PButtonInfra;
import com.soin.sgrm.model.pos.PButtonInfraFunction;
import com.soin.sgrm.model.pos.PButtonInfraLog;
import com.soin.sgrm.model.pos.PProject;
import com.soin.sgrm.model.pos.PSystemUser;
import com.soin.sgrm.model.pos.PTrafficSession;
import com.soin.sgrm.model.pos.PUser;
import com.soin.sgrm.response.JsonSheet;
import com.soin.sgrm.service.pos.PBaseSessionService;
import com.soin.sgrm.service.pos.PButtonInfraFunctionService;
import com.soin.sgrm.service.pos.PButtonInfraService;
import com.soin.sgrm.service.pos.PButtonInfralogService;
import com.soin.sgrm.service.pos.PProjectService;
import com.soin.sgrm.service.pos.PSystemService;
import com.soin.sgrm.service.pos.PTrafficSessionService;
import com.soin.sgrm.service.pos.PUserInfoService;
import com.soin.sgrm.utils.CommonUtils;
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
@RequestMapping(value = "/buttonSession")
public class ButtonSessionController extends BaseController {

	@Autowired
	PSystemService psystemService;

	@Autowired
	PButtonInfraService pbuttonInfraService;

	@Autowired
	PButtonInfraFunctionService pbuttonFunctionInfraService;
	@Autowired
	PBaseSessionService pBaseSessionService;
	@Autowired
	PButtonInfralogService pbuttonInfralogService;
	@Autowired
	PUserInfoService pUserInfoService;
	@Autowired
	PTrafficSessionService pTrafficService;
	@Autowired
	PProjectService projectService;
	@Autowired
	private Environment env;
	private final Environment environment;

	@Autowired
	public ButtonSessionController(Environment environment) {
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
			List<PBaseSession> buttons = pBaseSessionService.listBySystems(systems);
			model.addAttribute("buttons", buttons);
		} catch (Exception e) {
			Sentry.capture(e, "buttonSession");
			e.printStackTrace();
		}
		return "/baseSession/buttonSession";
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
			buttons = pBaseSessionService.findAllButton(sEcho, iDisplayStart, iDisplayLength, sSearch, dateRange,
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
			 PBaseSession baseSession=pBaseSessionService.findById(id);
			 PUser user= pUserInfoService.findUserById(getUserLogin().getId());
			 PTrafficSession trafficSession =new PTrafficSession();
			 String ociBastion = baseSession.getOciBastion();
				String ociTarget = baseSession.getOciTargetSources();
				String portSession = baseSession.getPortSession();
				
			    String tll=baseSession.getTimeLife().toString();
				String pythonScriptsPath = env.getProperty("fileStore.pythonscripts");
				String scriptName = "session_manager.py";
				String scriptPath = pythonScriptsPath + scriptName;
				PTrafficSession oldTrafficSession=pTrafficService.findByIdSessionAndUser(baseSession.getId(),getUserLogin().getId());
				Timestamp dateNow=CommonUtils.getSystemTimestamp();
				PProject project =projectService.findById(baseSession.getSystem().getProyectId());
				boolean isIns= project.getCode().equals("INS");
				String profile = isIns ? "INS_SESSION_MANAGER" : "SESSIONMANAGER"; // perfil opcional
				if(oldTrafficSession!=null) {
					Timestamp finishDate =oldTrafficSession.getDateFinish();
					if ( dateNow.after(finishDate) ) {
						String output=createSession( scriptPath,  profile, ociBastion, ociTarget, portSession, tll);
						dateNow=CommonUtils.getSystemTimestamp();
						oldTrafficSession.setDateCreate(dateNow);
						Integer secondsToAdd=baseSession.getTimeLife()*1000;
						oldTrafficSession.setDateFinish(new Timestamp(dateNow.getTime()+secondsToAdd));
						oldTrafficSession.setUser(user);
						oldTrafficSession.setAnswerSSH(output);
						oldTrafficSession.setSession(baseSession);
						res.setData(output.toString());
						boolean verification = output != null && output.toLowerCase().contains("ssh");
						if(verification) {
							pTrafficService.update(oldTrafficSession);
						}
						
						res.setStatus("success");
					}else {
						res.setData(oldTrafficSession.getAnswerSSH());
						res.setStatus("success");
					}
				}else {
					String output=createSession( scriptPath,  profile, ociBastion, ociTarget, portSession, tll);
					dateNow=CommonUtils.getSystemTimestamp();
					trafficSession.setDateCreate(dateNow);
					Integer secondsToAdd=baseSession.getTimeLife()*1000;
					trafficSession.setDateFinish(new Timestamp(dateNow.getTime()+secondsToAdd));
					trafficSession.setUser(user);
					trafficSession.setAnswerSSH(output);
					trafficSession.setSession(baseSession);
					res.setData(output.toString());
					boolean verification = output != null && output.toLowerCase().contains("ssh");
					if(verification) {
						pTrafficService.save(trafficSession);
					}
					
					res.setStatus("success");
				}
				
				
			return res;

		} catch (Exception e) {
			Sentry.capture(e, "buttonAction");
			res.setStatus("exception");
			res.setData(e.getMessage());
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
	
	public String createSession(String scriptPath, String profile,String ociBastion,String ociTarget,String portSession,String tll) throws IOException, InterruptedException {
		// Armar el comando con argumentos
		ProcessBuilder processBuilder = new ProcessBuilder("python3", scriptPath, "-p",profile, "-b",ociBastion, "-t",ociTarget,"--tport",portSession, "--tll_sec",tll);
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
		System.out.println("Código de salida: " + exitCode);
		return output.toString();
			
	}

}