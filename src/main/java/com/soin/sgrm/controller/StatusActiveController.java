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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.soin.sgrm.exception.Sentry;
import com.soin.sgrm.model.pos.PStatusActive;
import com.soin.sgrm.response.JsonSheet;
import com.soin.sgrm.service.pos.PStatusActiveService;
import com.soin.sgrm.utils.JsonResponse;
import com.soin.sgrm.utils.MyLevel;

@Controller
@RequestMapping(value = "/managementInfra/statusActive")
public class StatusActiveController extends BaseController {

	@Autowired
	PStatusActiveService pStatusActiveService;

	private final Environment environment;
	
	@Autowired
	public StatusActiveController(Environment environment) {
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

		return "/catalogs/statusActive";
	}

	@SuppressWarnings("rawtypes")
	@RequestMapping(value = { "/list" }, method = RequestMethod.GET)
	public @ResponseBody JsonSheet list(HttpServletRequest request, Locale locale, Model model) {

		try {

			JsonSheet<PStatusActive> statusButton = new JsonSheet<>();
			
			statusButton.setData(pStatusActiveService.findAll());
			return statusButton;

		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	@RequestMapping(path = "", method = RequestMethod.POST)
	public @ResponseBody JsonResponse save(HttpServletRequest request, @RequestBody PStatusActive addStatusActive) {
		JsonResponse res = new JsonResponse();
		try {
			res.setStatus("success");
			pStatusActiveService.save(addStatusActive);
			res.setMessage("Estado de activo agregado!");
		} catch (Exception e) {
			Sentry.capture(e, "typeActive");
			res.setStatus("exception");
			res.setMessage("Error al agregar estado de activo!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/", method = RequestMethod.PUT)
	public @ResponseBody JsonResponse update(HttpServletRequest request, @RequestBody PStatusActive uptStatusActive) {
		JsonResponse res = new JsonResponse();
		try {
			res.setStatus("success");
			pStatusActiveService.update(uptStatusActive);
			res.setMessage("Estado de activo modificado!");
		} catch (Exception e) {
			Sentry.capture(e, "typeActive");
			res.setStatus("exception");
			res.setMessage("Error al modificar estado de activo!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse delete(@PathVariable Long id, Model model) {
		JsonResponse res = new JsonResponse();
		try {
			res.setStatus("success");
			pStatusActiveService.delete(id);
			res.setMessage("Estado de activo eliminado!");
		} catch (Exception e) {
			Sentry.capture(e, "typeActive");
			res.setStatus("exception");
			res.setMessage("Error al eliminar el estado de activo!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
}