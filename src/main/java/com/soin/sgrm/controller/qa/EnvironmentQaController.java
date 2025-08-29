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
import com.soin.sgrm.model.pos.PEnvironmentQa;
import com.soin.sgrm.response.JsonSheet;
import com.soin.sgrm.service.pos.PEnvironmentQaService;
import com.soin.sgrm.utils.JsonResponse;
import com.soin.sgrm.utils.MyLevel;

@Controller
@RequestMapping("/admin/EnvironmentQa")
public class EnvironmentQaController extends BaseController {
	public static final Logger logger = Logger.getLogger(PEnvironmentQa.class);

	@Autowired
	PEnvironmentQaService pEnvironmentQaService;
	

	@RequestMapping(value = { "", "/" }, method = RequestMethod.GET)
	public String index(HttpServletRequest request, Locale locale, Model model, HttpSession session) {
		model.addAttribute("environmentsQa", pEnvironmentQaService.findAll());
		model.addAttribute("environmentQa", new PEnvironmentQa());

		return "/admin/EnvironmentQa/EnvironmentQa";

	}

	@SuppressWarnings("rawtypes")
	@RequestMapping(value = { "/list" }, method = RequestMethod.GET)
	public @ResponseBody JsonSheet list(HttpServletRequest request, Locale locale, Model model) {
		JsonSheet<PEnvironmentQa> EnvironmentQa = new JsonSheet<>();
		try {
			EnvironmentQa.setData(pEnvironmentQaService.findAll());
			return EnvironmentQa;

		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	@RequestMapping(path = "", method = RequestMethod.POST)
	public @ResponseBody JsonResponse save(HttpServletRequest request, @RequestBody PEnvironmentQa addEnvironmentQa) {
		JsonResponse res = new JsonResponse();
		try {
			
			pEnvironmentQaService.save(addEnvironmentQa);
			res.setStatus("success");
			res.setMessage("¡Nuevo ambiente creado!");
		} catch (Exception e) {
			Sentry.capture(e, "environmentQa");
			res.setStatus("error");
			res.setMessage("Error al agregar el proyecto!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/", method = RequestMethod.PUT)
	public @ResponseBody JsonResponse update(HttpServletRequest request, @RequestBody PEnvironmentQa uptEnvironmentQa) {
		JsonResponse res = new JsonResponse();
		try {
			PEnvironmentQa EnvironmentQa = pEnvironmentQaService.findById(uptEnvironmentQa.getId());

			if (EnvironmentQa == null) {
				res.setStatus("error");
				res.setMessage("El ambiente no existe.");
				return res;
			}
			pEnvironmentQaService.update(uptEnvironmentQa);

			res.setStatus("success");
			res.setMessage("¡ambiente actualizado correctamente!");
		} catch (Exception e) {
			Sentry.capture(e, "environmentQa");
			res.setStatus("error");
			res.setMessage("Error al modificar el ambiente!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse delete(@PathVariable Long id, Model model) {
		JsonResponse res = new JsonResponse();
		try {
			PEnvironmentQa option = pEnvironmentQaService.findById(id);
			if (option == null) {
				res.setStatus("error");
				res.setMessage("La opción con ID " + id + " no existe.");
				return res;
			}
		

			pEnvironmentQaService.delete(id);
			res.setStatus("success");
			res.setMessage("¡ambiente eliminado correctamente!");
		} catch (Exception e) {
			Sentry.capture(e, "environmentQa");
			res.setStatus("error");
			res.setMessage("Error al eliminar el ambiente!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
}
