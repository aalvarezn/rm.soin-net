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
import com.soin.sgrm.model.pos.PSystemQa;
import com.soin.sgrm.response.JsonSheet;
import com.soin.sgrm.service.pos.PSystemQaService;
import com.soin.sgrm.utils.JsonResponse;
import com.soin.sgrm.utils.MyLevel;

@Controller
@RequestMapping("/admin/SystemQa")
public class SystemQaController extends BaseController {
	public static final Logger logger = Logger.getLogger(PSystemQa.class);

	@Autowired
	PSystemQaService pSystemQaService;
	

	@RequestMapping(value = { "", "/" }, method = RequestMethod.GET)
	public String index(HttpServletRequest request, Locale locale, Model model, HttpSession session) {
		model.addAttribute("systemsQa", pSystemQaService.findAll());
		model.addAttribute("systemQa", new PSystemQa());

		return "/admin/SystemQa/SystemQa";

	}

	@SuppressWarnings("rawtypes")
	@RequestMapping(value = { "/list" }, method = RequestMethod.GET)
	public @ResponseBody JsonSheet list(HttpServletRequest request, Locale locale, Model model) {
		JsonSheet<PSystemQa> SystemQa = new JsonSheet<>();
		try {
			SystemQa.setData(pSystemQaService.findAll());
			return SystemQa;

		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	@RequestMapping(path = "", method = RequestMethod.POST)
	public @ResponseBody JsonResponse save(HttpServletRequest request, @RequestBody PSystemQa addSystemQa) {
		JsonResponse res = new JsonResponse();
		try {
			
			pSystemQaService.save(addSystemQa);
			res.setStatus("success");
			res.setMessage("¡Nuevo sistema creado!");
		} catch (Exception e) {
			Sentry.capture(e, "systemQa");
			res.setStatus("error");
			res.setMessage("Error al agregar el sistema!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/", method = RequestMethod.PUT)
	public @ResponseBody JsonResponse update(HttpServletRequest request, @RequestBody PSystemQa uptSystemQa) {
		JsonResponse res = new JsonResponse();
		try {
			PSystemQa SystemQa = pSystemQaService.findById(uptSystemQa.getId());

			if (SystemQa == null) {
				res.setStatus("error");
				res.setMessage("El sistema no existe.");
				return res;
			}
			pSystemQaService.update(uptSystemQa);

			res.setStatus("success");
			res.setMessage("¡sistema actualizado correctamente!");
		} catch (Exception e) {
			Sentry.capture(e, "systemQa");
			res.setStatus("error");
			res.setMessage("Error al modificar el sistema!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse delete(@PathVariable Long id, Model model) {
		JsonResponse res = new JsonResponse();
		try {
			PSystemQa option = pSystemQaService.findById(id);
			if (option == null) {
				res.setStatus("error");
				res.setMessage("La opción con ID " + id + " no existe.");
				return res;
			}
		

			pSystemQaService.delete(id);
			res.setStatus("success");
			res.setMessage("¡sistema eliminado correctamente!");
		} catch (Exception e) {
			Sentry.capture(e, "systemQa");
			res.setStatus("error");
			res.setMessage("Error al eliminar el proyecto!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
}
