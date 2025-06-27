package com.soin.sgrm.controller.admin;

import java.util.Locale;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import com.soin.sgrm.controller.BaseController;
import com.soin.sgrm.exception.Sentry;
import com.soin.sgrm.model.pos.POption;
import com.soin.sgrm.response.JsonSheet;
import com.soin.sgrm.service.pos.POptionService;
import com.soin.sgrm.utils.JsonResponse;
import com.soin.sgrm.utils.MyLevel;

@Controller
@RequestMapping("/admin/option")
public class OptionController extends BaseController {
	public static final Logger logger = Logger.getLogger(POption.class);

	@Autowired
	POptionService pOptionService;

	@RequestMapping(value = "/", method = RequestMethod.GET)
	public String index(HttpServletRequest request, Locale locale, Model model, HttpSession session) {

		model.addAttribute("options", pOptionService.findAll());
		model.addAttribute("option", new POption());

		return "/admin/option/option";
	}

	@SuppressWarnings("rawtypes")
	@RequestMapping(value = { "/list" }, method = RequestMethod.GET)
	public @ResponseBody JsonSheet list(HttpServletRequest request, Locale locale, Model model) {
		JsonSheet<POption> option = new JsonSheet<>();
		try {

			option.setData(pOptionService.findAll());
			return option;

		} catch (Exception e) {
			Sentry.capture(e, "option");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}

		return null;
	}

	@RequestMapping(path = "", method = RequestMethod.POST)
	public @ResponseBody JsonResponse save(@RequestBody POption addOption) {
		JsonResponse res = new JsonResponse();
		try {
			pOptionService.save(addOption);
			res.setStatus("success");
			res.setMessage("¡Nueva opción creada!");
		} catch (Exception e) {
			Sentry.capture(e, "option");
			res.setStatus("error");
			res.setMessage("Error al crear la opción");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/", method = RequestMethod.PUT)
	public @ResponseBody JsonResponse update(@RequestBody POption uptOption) {
		JsonResponse res = new JsonResponse();
		try {
			POption Option = pOptionService.findById(uptOption.getId());

			if (Option == null) {
				res.setStatus("error");
				res.setMessage("La opcion no existe.");
				return res;
			}
			pOptionService.update(uptOption);
            
			res.setStatus("success");
			res.setMessage("¡Opcion actualizada correctamente!");
		} catch (Exception e) {
			Sentry.capture(e, "option");
			res.setStatus("error");
			res.setMessage("Error al actualizar la opcion.");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse delete(@PathVariable Long id) {
		JsonResponse res = new JsonResponse();
		try {
			POption option = pOptionService.findById(id);
			if (option == null) {
				res.setStatus("error");
				res.setMessage("La opción con ID " + id + " no existe.");
				return res;
			}

			pOptionService.delete(id);
			res.setStatus("success");
			res.setMessage("¡Opción eliminada correctamente!");
		} catch (Exception e) {
			Sentry.capture(e, "option");
			res.setStatus("error");
			res.setMessage("Error al eliminar la opción.");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

}
