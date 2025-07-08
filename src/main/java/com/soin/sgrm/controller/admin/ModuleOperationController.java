package com.soin.sgrm.controller.admin;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.soin.sgrm.controller.BaseController;
import com.soin.sgrm.exception.Sentry;
import com.soin.sgrm.model.pos.PBaseSession;
import com.soin.sgrm.model.pos.PButtonInfraFunction;
import com.soin.sgrm.model.pos.PModuleOperation;
import com.soin.sgrm.model.pos.PProcess;
import com.soin.sgrm.model.pos.PSystem;
import com.soin.sgrm.model.pos.PSystemInfo;
import com.soin.sgrm.model.pos.PUser;
import com.soin.sgrm.model.pos.PUserInfo;
import com.soin.sgrm.response.JsonSheet;
import com.soin.sgrm.service.pos.PBaseSessionService;
import com.soin.sgrm.service.pos.PButtonInfraFunctionService;
import com.soin.sgrm.service.pos.PModuleOperationService;
import com.soin.sgrm.service.pos.PProcessService;
import com.soin.sgrm.service.pos.PSystemService;
import com.soin.sgrm.service.pos.PUserInfoService;
import com.soin.sgrm.utils.Constant;
import com.soin.sgrm.utils.JsonResponse;
import com.soin.sgrm.utils.MyLevel;

@Controller
@RequestMapping(value = "/admin/moduleOperation")
public class ModuleOperationController extends BaseController {

	@Autowired
	PModuleOperationService pModuleOperationService;

	@Autowired
	PProcessService pProcessService;

	public static final Logger logger = Logger.getLogger(ModuleOperationController.class);

	@RequestMapping(value = "/", method = RequestMethod.GET)
	public String index(HttpServletRequest request, Locale locale, Model model, HttpSession session,
			RedirectAttributes redirectAttributes) {

		model.addAttribute("moduleOperation", pModuleOperationService.findAll());
		model.addAttribute("moduleOperations", new PModuleOperation());
		model.addAttribute("processes", pProcessService.findAll());
		model.addAttribute("process", new PProcess());

		return "admin/moduleOperation/moduleOperation";
	}

	@SuppressWarnings("rawtypes")
	@RequestMapping(value = { "/list" }, method = RequestMethod.GET)
	public @ResponseBody JsonSheet list(HttpServletRequest request, Locale locale, Model model) {

		try {

			JsonSheet<PModuleOperation> moduleoperation = new JsonSheet<>();

			moduleoperation.setData(pModuleOperationService.findAll());
			return moduleoperation;

		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	@RequestMapping(path = "", method = RequestMethod.POST)
	public @ResponseBody JsonResponse save(HttpServletRequest request, @RequestBody PModuleOperation module) {
		JsonResponse res = new JsonResponse();
		try {
			Set<PProcess> processesToSave = new HashSet<>();
			if (module.getProcessId() != null) {
				for (Long processId : module.getProcessId()) {
					PProcess process = pProcessService.findById(processId);
					if (process != null) {
						processesToSave.add(process);
					}
				}
			}

			module.setProcessList(processesToSave);
			pModuleOperationService.save(module);
			res.setStatus("success");
			res.setMessage("Modulo guardado correctamente.");
		} catch (Exception e) {
			Sentry.capture(e, "moduleOperation");
			res.setStatus("exception");
			res.setMessage("Error al guardar el modulo.");
		}
		return res;
	}

	@RequestMapping(path = "/{id}", method = RequestMethod.PUT)
	public @ResponseBody JsonResponse update(HttpServletRequest request, @PathVariable Long id, @RequestBody PModuleOperation uptModule) {
	    JsonResponse res = new JsonResponse();
	    try {
	        PModuleOperation existingModule = pModuleOperationService.findById(id);

	        if (existingModule == null) {
	            res.setStatus("error");
	            res.setMessage("El modulo no existe.");
	            return res;
	        }

	        existingModule.setName(uptModule.getName());
	        existingModule.setDescription(uptModule.getDescription());
	        existingModule.setStatus(uptModule.isStatus());

	        Set<PProcess> updatedProcesses = new HashSet<>();
	        if (uptModule.getProcessId() != null) {
	            for (Long processId : uptModule.getProcessId()) {
	                PProcess process = pProcessService.findById(processId);
	                if (process != null) {
	                    updatedProcesses.add(process);
	                }
	            }
	        }

	        existingModule.setProcessList(updatedProcesses);

	        pModuleOperationService.update(existingModule);

	        res.setStatus("success");
	        res.setMessage("Módulo actualizado correctamente.");
	    } catch (Exception e) {
	        Sentry.capture(e, "moduleOperationUpdate");
	        res.setStatus("exception");
	        res.setMessage("Error al actualizar el módulo.");
	    }
	    return res;
	}

	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse delete(@PathVariable Long id, Model model) {
		JsonResponse res = new JsonResponse();
		try {
			res.setStatus("success");
			pModuleOperationService.delete(id);
			res.setMessage("Sesion Elimindada!");
		} catch (Exception e) {
			Sentry.capture(e, "moduleOperation");
			res.setStatus("exception");
			res.setMessage("Error al eliminar el modulo");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
}