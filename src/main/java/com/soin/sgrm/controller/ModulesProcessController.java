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
import com.soin.sgrm.model.pos.PModuleOperation;
import com.soin.sgrm.model.pos.PModuleRFC;
import com.soin.sgrm.model.pos.PModuleRelease;
import com.soin.sgrm.model.pos.PProcess;
import com.soin.sgrm.model.pos.PProject;
import com.soin.sgrm.model.pos.PRFC_WithoutRelease;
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
import com.soin.sgrm.service.pos.PProcessService;
import com.soin.sgrm.service.pos.PProjectService;
import com.soin.sgrm.service.pos.PSigesService;
import com.soin.sgrm.service.pos.PSystemService;
import com.soin.sgrm.utils.JsonResponse;
import com.soin.sgrm.utils.MyLevel;

@Controller
@RequestMapping("/actionModule")
public class ModulesProcessController extends BaseController {
	public static final Logger logger = Logger.getLogger(ModulesProcessController.class);


	
	@Autowired 
	PModuleReleaseService  pModuleReleaseService;
	@Autowired 
	PModuleRFCService  pModuleRFCService;
	
	@Autowired 
	PModuleOperationService  pModuleOperationService;
	
	@Autowired
	PProcessService pProcessService;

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
	@RequestMapping(value = { "/list/{type}/{id}" }, method = RequestMethod.GET)
	public @ResponseBody JsonSheet list(HttpServletRequest request, Locale locale, Model model,@PathVariable Long type,@PathVariable Integer id) {
		
		try {
				if(type==1) {
					JsonSheet<PModuleRelease> moduleRelease = new JsonSheet<>();
					moduleRelease.setData(pModuleReleaseService.findByIdRelease(id));
					return moduleRelease;
				}else {
					JsonSheet<PModuleRFC> moduleRFC = new JsonSheet<>();
					moduleRFC.setData(pModuleRFCService.findByIdRFC(id.longValue()));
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
			Long processId=addModuleRelease.getProcessId();
			Long moduleId=addModuleRelease.getModuleId();
			Integer releaseId=addModuleRelease.getReleaseId();
			if(pModuleReleaseService.verificationRegister(releaseId,moduleId,processId)) {
				res.setStatus("success");
				res.setMessage("El registro ya se encuentra agregado!");
			}else {
				res.setStatus("success");
				PProcess process=pProcessService.findById(processId);
				PModuleOperation module=pModuleOperationService.findById(moduleId);
				addModuleRelease.setModule(module);
				addModuleRelease.setProcess(process);
				PReleaseUserFast release= new PReleaseUserFast();
				release.setId(releaseId);
				addModuleRelease.setRelease(release);
				pModuleReleaseService.save(addModuleRelease);
				res.setMessage("Se agrega correctamente el registro!");
			}
			
		} catch (Exception e) {
			Sentry.capture(e, "moduleRelease");
			res.setStatus("error");
			res.setMessage("Error al agregar moduleRelease!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
	@RequestMapping(value = "/moduleRelease/delete/{id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse delete(@PathVariable Long id, Model model) {
		JsonResponse res = new JsonResponse();
		try {
			pModuleReleaseService.delete(id);
			res.setStatus("success");
			res.setMessage("Se elimino correctamente el registro!");
		} catch (Exception e) {
			Sentry.capture(e, "moduleRelease");
			res.setStatus("error");
			res.setMessage("Error al eliminar el moduleRelease!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
	
	@RequestMapping(value = "/moduleRelease/deleteAll/{id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse deleteAll(@PathVariable Integer id, Model model) {
		JsonResponse res = new JsonResponse();
		try {
			pModuleReleaseService.deleteAllByRelease(id);
			res.setStatus("success");
			res.setMessage("Se eliminaron los registros correctamente!");
		} catch (Exception e) {
			Sentry.capture(e, "moduleReleaseDeleteAll");
			res.setStatus("error");
			res.setMessage("Error al eliminar los modulos!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
	
	@RequestMapping(path = "/moduleRFC", method = RequestMethod.POST)
	public @ResponseBody JsonResponse savemoduleRFC(HttpServletRequest request, @RequestBody PModuleRFC addModuleRFC) {
		JsonResponse res = new JsonResponse();
		try {
			Long processId=addModuleRFC.getProcessId();
			Long moduleId=addModuleRFC.getModuleId();
			Long rfcId=addModuleRFC.getRfcId();
			if(pModuleRFCService.verificationRegisterRFC(rfcId,moduleId,processId)) {
				res.setStatus("success");
				res.setMessage("El registro ya se encuentra agregado!");
			}else {
				res.setStatus("success");
				PProcess process=pProcessService.findById(processId);
				PModuleOperation module=pModuleOperationService.findById(moduleId);
				addModuleRFC.setModule(module);
				addModuleRFC.setProcess(process);
				PRFC_WithoutRelease rfc= new PRFC_WithoutRelease();
				rfc.setId(rfcId);
				addModuleRFC.setRfc(rfc);
				pModuleRFCService.save(addModuleRFC);
				res.setMessage("Se agrega correctamente el registro!");
			}
			
		} catch (Exception e) {
			Sentry.capture(e, "moduleRFC");
			res.setStatus("error");
			res.setMessage("Error al agregar moduleRFC!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
	@RequestMapping(value = "/moduleRFC/delete/{id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse deleteModuleRFC(@PathVariable Long id, Model model) {
		JsonResponse res = new JsonResponse();
		try {
			pModuleRFCService.delete(id);
			res.setStatus("success");
			res.setMessage("Se elimino correctamente el registro!");
		} catch (Exception e) {
			Sentry.capture(e, "moduleRFC");
			res.setStatus("error");
			res.setMessage("Error al eliminar el moduleRelease!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
	
	@RequestMapping(value = "/moduleRFC/deleteAll/{id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse deleteAllModuleRFC(@PathVariable Long id, Model model) {
		JsonResponse res = new JsonResponse();
		try {
			pModuleRFCService.deleteAllByRFC(id);
			res.setStatus("success");
			res.setMessage("Se eliminaron los registros correctamente!");
		} catch (Exception e) {
			Sentry.capture(e, "moduleRFCDeleteAll");
			res.setStatus("error");
			res.setMessage("Error al eliminar los modulos!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
}
