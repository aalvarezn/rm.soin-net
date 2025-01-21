package com.soin.sgrm.controller;

import java.util.List;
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
import com.soin.sgrm.model.pos.PStatusButton;
import com.soin.sgrm.response.JsonSheet;
import com.soin.sgrm.service.pos.PStatusButtonService;
import com.soin.sgrm.utils.JsonResponse;
import com.soin.sgrm.utils.MyLevel;

@Controller
@RequestMapping(value = "/management/buttonStatus")
public class ButtonStatusController extends BaseController {

	@Autowired
	PStatusButtonService pStatusButtonService;

	private final Environment environment;

	@Autowired
	public ButtonStatusController(Environment environment) {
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

		return "/buttons/buttonStatus";
	}

	@SuppressWarnings("rawtypes")
	@RequestMapping(value = { "/list" }, method = RequestMethod.GET)
	public @ResponseBody JsonSheet list(HttpServletRequest request, Locale locale, Model model) {

		try {

			JsonSheet<PStatusButton> statusButton = new JsonSheet<>();
			List<PStatusButton> listStatusButton=pStatusButtonService.findAll();
			statusButton.setData(listStatusButton);
		
			return statusButton;

		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	@RequestMapping(path = "", method = RequestMethod.POST)
	public @ResponseBody JsonResponse save(HttpServletRequest request, @RequestBody PStatusButton addStatusButton) {
		JsonResponse res = new JsonResponse();
		try {
			res.setStatus("success");
			pStatusButtonService.save(addStatusButton);
			res.setMessage("Estado de boton agregado!");
		} catch (Exception e) {
			Sentry.capture(e, "statusButton");
			res.setStatus("exception");
			res.setMessage("Error al agregar estado de boton!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/", method = RequestMethod.PUT)
	public @ResponseBody JsonResponse update(HttpServletRequest request, @RequestBody PStatusButton uptStatusButton) {
		JsonResponse res = new JsonResponse();
		try {
			res.setStatus("success");
			pStatusButtonService.update(uptStatusButton);
			res.setMessage("Estado de boton modificado!");
		} catch (Exception e) {
			Sentry.capture(e, "statusButton");
			res.setStatus("exception");
			res.setMessage("Error al modificar estado de boton!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse delete(@PathVariable Long id, Model model) {
		JsonResponse res = new JsonResponse();
		try {
			res.setStatus("success");
			pStatusButtonService.delete(id);
			res.setMessage("Estado de boton eliminado!");
		} catch (Exception e) {
			Sentry.capture(e, "statusButton");
			res.setStatus("exception");
			res.setMessage("Error al eliminar el estado de boton!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
}