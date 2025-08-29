package com.soin.sgrm.controller.qa;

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
import com.soin.sgrm.model.pos.PTypeProjectQa;
import com.soin.sgrm.model.pos.PTypeProjectQa;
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
import com.soin.sgrm.service.pos.PTypeProjectQaService;
import com.soin.sgrm.utils.JsonResponse;
import com.soin.sgrm.utils.MyLevel;

@Controller
@RequestMapping("/admin/typeProjectQa")
public class TypeProjectQaController extends BaseController {
	public static final Logger logger = Logger.getLogger(PTypeProjectQa.class);

	@Autowired
	PTypeProjectQaService pTypeProjectQaService;
	

	@RequestMapping(value = { "", "/" }, method = RequestMethod.GET)
	public String index(HttpServletRequest request, Locale locale, Model model, HttpSession session) {
		model.addAttribute("typeProjectsQa", pTypeProjectQaService.findAll());
		model.addAttribute("typeProjectQa", new PTypeProjectQa());

		return "/admin/TypeProjectQa/TypeProjectQa";

	}

	@SuppressWarnings("rawtypes")
	@RequestMapping(value = { "/list" }, method = RequestMethod.GET)
	public @ResponseBody JsonSheet list(HttpServletRequest request, Locale locale, Model model) {
		JsonSheet<PTypeProjectQa> TypeProjectQa = new JsonSheet<>();
		try {
			TypeProjectQa.setData(pTypeProjectQaService.findAll());
			return TypeProjectQa;

		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	@RequestMapping(path = "", method = RequestMethod.POST)
	public @ResponseBody JsonResponse save(HttpServletRequest request, @RequestBody PTypeProjectQa addTypeProjectQa) {
		JsonResponse res = new JsonResponse();
		try {
			
			pTypeProjectQaService.save(addTypeProjectQa);
			res.setStatus("success");
			res.setMessage("¡Nuevo proyecto creado!");
		} catch (Exception e) {
			Sentry.capture(e, "TypeProjectQa");
			res.setStatus("error");
			res.setMessage("Error al agregar el proyecto!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/", method = RequestMethod.PUT)
	public @ResponseBody JsonResponse update(HttpServletRequest request, @RequestBody PTypeProjectQa uptTypeProjectQa) {
		JsonResponse res = new JsonResponse();
		try {
			PTypeProjectQa TypeProjectQa = pTypeProjectQaService.findById(uptTypeProjectQa.getId());

			if (TypeProjectQa == null) {
				res.setStatus("error");
				res.setMessage("La verificacion no existe.");
				return res;
			}
			pTypeProjectQaService.update(uptTypeProjectQa);

			res.setStatus("success");
			res.setMessage("¡proyecto actualizada correctamente!");
		} catch (Exception e) {
			Sentry.capture(e, "TypeProjectQa");
			res.setStatus("error");
			res.setMessage("Error al modificar el proyecto!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse delete(@PathVariable Long id, Model model) {
		JsonResponse res = new JsonResponse();
		try {
			PTypeProjectQa option = pTypeProjectQaService.findById(id);
			if (option == null) {
				res.setStatus("error");
				res.setMessage("La opción con ID " + id + " no existe.");
				return res;
			}
		

			pTypeProjectQaService.delete(id);
			res.setStatus("success");
			res.setMessage("¡verificacion eliminada correctamente!");
		} catch (Exception e) {
			Sentry.capture(e, "TypeProjectQa");
			res.setStatus("error");
			res.setMessage("Error al eliminar el proyecto!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
}
