package com.soin.sgrm.controller;

import java.util.Locale;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.soin.sgrm.controller.BaseController;
import com.soin.sgrm.exception.Sentry;
import com.soin.sgrm.model.EmailTemplate;
import com.soin.sgrm.model.Project;
import com.soin.sgrm.model.RFC;
import com.soin.sgrm.model.Siges;
import com.soin.sgrm.model.System;
import com.soin.sgrm.model.SystemInfo;
import com.soin.sgrm.model.pos.PEmailTemplate;
import com.soin.sgrm.model.pos.PModuleRFC;
import com.soin.sgrm.model.pos.PModuleRelease;
import com.soin.sgrm.model.pos.PProcess;
import com.soin.sgrm.model.pos.PProject;
import com.soin.sgrm.model.pos.PReleaseUserFast;
import com.soin.sgrm.model.pos.PSiges;
import com.soin.sgrm.model.pos.PSystemInfo;
import com.soin.sgrm.response.JsonSheet;
import com.soin.sgrm.service.EmailTemplateService;
import com.soin.sgrm.service.ProjectService;
import com.soin.sgrm.service.SigesService;
import com.soin.sgrm.service.SystemService;
import com.soin.sgrm.service.pos.PEmailTemplateService;
import com.soin.sgrm.service.pos.PModuleOperationService;
import com.soin.sgrm.service.pos.PModuleRFCService;
import com.soin.sgrm.service.pos.PModuleReleaseService;
import com.soin.sgrm.service.pos.PProjectService;
import com.soin.sgrm.service.pos.PSigesService;
import com.soin.sgrm.service.pos.PSystemService;
import com.soin.sgrm.utils.JsonResponse;
import com.soin.sgrm.utils.MyLevel;

@Controller
@RequestMapping("/moduleRelease")
public class ModulesProcessController extends BaseController {
	public static final Logger logger = Logger.getLogger(ModulesProcessController.class);


	
	@Autowired 
	PModuleReleaseService  pModuleReleaseService;
	@Autowired 
	PModuleRFCService  pModuleRFCService;
	
	@Autowired 
	PModuleOperationService  pModuleOperationService;
	

	private final Environment environment;
	
	
	@Autowired
	public ModulesProcessController(Environment environment) {
		this.environment = environment;
	}

	public String profileActive() {
		String[] activeProfiles = environment.getActiveProfiles();
		for (String profile : activeProfiles) {
			return profile;
		}
		return "";
	}

	

	@SuppressWarnings("rawtypes")
	@RequestMapping(value = { "/list/{type}" }, method = RequestMethod.GET)
	public @ResponseBody JsonSheet list(HttpServletRequest request, Locale locale, Model model,@PathVariable Long type) {
		
		try {
				if(type==1) {
					JsonSheet<PModuleRelease> moduleRelease = new JsonSheet<>();
					moduleRelease.setData(pModuleReleaseService.findAll());
					return moduleRelease;
				}else {
					JsonSheet<PModuleRFC> moduleRFC = new JsonSheet<>();
					moduleRFC.setData(pModuleRFCService.findAll());
					return moduleRFC;
				}
				
				
			
			
			
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	@RequestMapping(path = "/moduleRelease", method = RequestMethod.POST)
	public @ResponseBody JsonResponse save(HttpServletRequest request, @RequestBody PModuleRelease addModuleRelease) {
		JsonResponse res = new JsonResponse();
		try {
			res.setStatus("success");
		/*	addModuleRelease.setModule(module);
			addModuleRelease.setProcess(process);*/
			PReleaseUserFast release= new PReleaseUserFast();
			release.setId(addModuleRelease.getReleaseId());
			addModuleRelease.setRelease(release);
			
			
			


		} catch (Exception e) {
			Sentry.capture(e, "siges");
			res.setStatus("error");
			res.setMessage("Error al agregar siges!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/moduleRelease", method = RequestMethod.PUT)
	public @ResponseBody JsonResponse update(HttpServletRequest request, @RequestBody Siges uptModuleRelease) {
		JsonResponse res = new JsonResponse();
		try {
			
				
			
			

		} catch (Exception e) {
			Sentry.capture(e, "siges");
			res.setStatus("error");
			res.setMessage("Error al modificar siges!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/moduleRelease/{id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse delete(@PathVariable Long id, Model model) {
		JsonResponse res = new JsonResponse();
		try {
			
		} catch (Exception e) {
			Sentry.capture(e, "siges");
			res.setStatus("error");
			res.setMessage("Error al eliminar el siges!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
	
	@RequestMapping(value = "/moduleReleaseDeleteAll/{id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse deleteAll(@PathVariable Long id, Model model) {
		JsonResponse res = new JsonResponse();
		try {
			
		} catch (Exception e) {
			Sentry.capture(e, "siges");
			res.setStatus("error");
			res.setMessage("Error al eliminar el siges!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
}
