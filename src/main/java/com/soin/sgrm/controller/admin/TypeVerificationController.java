package com.soin.sgrm.controller.admin;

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
import com.soin.sgrm.model.pos.POption;
import com.soin.sgrm.model.pos.PProject;
import com.soin.sgrm.model.pos.PSiges;
import com.soin.sgrm.model.pos.PSystemInfo;
import com.soin.sgrm.model.pos.PTypeVerification;
import com.soin.sgrm.response.JsonSheet;
import com.soin.sgrm.service.EmailTemplateService;
import com.soin.sgrm.service.ProjectService;
import com.soin.sgrm.service.SigesService;
import com.soin.sgrm.service.SystemService;
import com.soin.sgrm.service.pos.PBaseSessionService;
import com.soin.sgrm.service.pos.PCheckListService;
import com.soin.sgrm.service.pos.PEmailTemplateService;
import com.soin.sgrm.service.pos.PProjectService;
import com.soin.sgrm.service.pos.PSigesService;
import com.soin.sgrm.service.pos.PSystemService;
import com.soin.sgrm.service.pos.PTypeVerificationService;
import com.soin.sgrm.utils.JsonResponse;
import com.soin.sgrm.utils.MyLevel;

@Controller
@RequestMapping("/admin/typeVerification")
public class TypeVerificationController extends BaseController {
	public static final Logger logger = Logger.getLogger(PTypeVerification.class);

	@Autowired
	PTypeVerificationService pTypeVerificationService;
	
	@Autowired
	PCheckListService pCheckListService;

	@RequestMapping(value = { "", "/" }, method = RequestMethod.GET)
	public String index(HttpServletRequest request, Locale locale, Model model, HttpSession session) {
		model.addAttribute("typeVerifications", pTypeVerificationService.findAll());
		model.addAttribute("typeVerification", new PTypeVerification());

		return "/admin/typeVerification/typeVerification";

	}

	@SuppressWarnings("rawtypes")
	@RequestMapping(value = { "/list" }, method = RequestMethod.GET)
	public @ResponseBody JsonSheet list(HttpServletRequest request, Locale locale, Model model) {
		JsonSheet<PTypeVerification> typeverification = new JsonSheet<>();
		try {
			typeverification.setData(pTypeVerificationService.findAll());
			return typeverification;

		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	@RequestMapping(path = "", method = RequestMethod.POST)
	public @ResponseBody JsonResponse save(HttpServletRequest request, @RequestBody PTypeVerification addTypeVerification) {
		JsonResponse res = new JsonResponse();
		try {
			
			pTypeVerificationService.save(addTypeVerification);
			res.setStatus("success");
			res.setMessage("¡Nueva verificacion creada!");
		} catch (Exception e) {
			Sentry.capture(e, "typeVerification");
			res.setStatus("error");
			res.setMessage("Error al agregar la verificacion!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/", method = RequestMethod.PUT)
	public @ResponseBody JsonResponse update(HttpServletRequest request, @RequestBody PTypeVerification uptTypeVerification) {
		JsonResponse res = new JsonResponse();
		try {
			PTypeVerification typeverification = pTypeVerificationService.findById(uptTypeVerification.getId());

			if (typeverification == null) {
				res.setStatus("error");
				res.setMessage("La verificacion no existe.");
				return res;
			}
			pTypeVerificationService.update(uptTypeVerification);

			res.setStatus("success");
			res.setMessage("¡verificacion actualizada correctamente!");
		} catch (Exception e) {
			Sentry.capture(e, "typeVerification");
			res.setStatus("error");
			res.setMessage("Error al modificar la verificacion!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse delete(@PathVariable Long id, Model model) {
		JsonResponse res = new JsonResponse();
		try {
			PTypeVerification option = pTypeVerificationService.findById(id);
			if (option == null) {
				res.setStatus("error");
				res.setMessage("La opción con ID " + id + " no existe.");
				return res;
			}
		

			pTypeVerificationService.delete(id);
			res.setStatus("success");
			res.setMessage("¡verificacion eliminada correctamente!");
		} catch (Exception e) {
			Sentry.capture(e, "typeVerification");
			res.setStatus("error");
			res.setMessage("Error al eliminar la verificacion!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
}
