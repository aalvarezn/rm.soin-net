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
import com.soin.sgrm.model.pos.PButtonInfraFunction;
import com.soin.sgrm.response.JsonSheet;
import com.soin.sgrm.service.pos.PButtonInfraFunctionService;
import com.soin.sgrm.utils.Constant;
import com.soin.sgrm.utils.JsonResponse;
import com.soin.sgrm.utils.MyLevel;

@Controller
@RequestMapping(value = "/management/buttonFunction")
public class ButtonFunctionController extends BaseController {

	@Autowired
	PButtonInfraFunctionService pButtonInfraFunctionService;

	private final Environment environment;
	
	@Autowired
	public ButtonFunctionController(Environment environment) {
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

		return "/buttons/buttonFunction";
	}

	@SuppressWarnings("rawtypes")
	@RequestMapping(value = { "/list" }, method = RequestMethod.GET)
	public @ResponseBody JsonSheet list(HttpServletRequest request, Locale locale, Model model) {

		try {

			JsonSheet<PButtonInfraFunction> statusButton = new JsonSheet<>();
			
			statusButton.setData(pButtonInfraFunctionService.findAll());
			return statusButton;

		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	@RequestMapping(path = "", method = RequestMethod.POST)
	public @ResponseBody JsonResponse save(HttpServletRequest request, @RequestBody PButtonInfraFunction addStatusButton) {
		JsonResponse res = new JsonResponse();
		try {
			res.setStatus("success");
			if(addStatusButton.getStatus().equals("1")) {
				addStatusButton.setColor(Constant.ONFUNCTION);
			}else {
				addStatusButton.setColor(Constant.OFFFUNCTION);
			}
			pButtonInfraFunctionService.save(addStatusButton);
			res.setMessage("Funcion de boton agregado!");
		} catch (Exception e) {
			Sentry.capture(e, "statusButton");
			res.setStatus("exception");
			res.setMessage("Error al agregar funcion de boton!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/", method = RequestMethod.PUT)
	public @ResponseBody JsonResponse update(HttpServletRequest request, @RequestBody PButtonInfraFunction uptStatusButton) {
		JsonResponse res = new JsonResponse();
		try {
			res.setStatus("success");
			if(uptStatusButton.getStatus().equals("1")) {
				uptStatusButton.setColor(Constant.ONFUNCTION);
			}else {
				uptStatusButton.setColor(Constant.OFFFUNCTION);
			}
			pButtonInfraFunctionService.update(uptStatusButton);
			res.setMessage("Funcion de boton modificado!");
		} catch (Exception e) {
			Sentry.capture(e, "statusButton");
			res.setStatus("exception");
			res.setMessage("Error al modificar funcion de boton!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse delete(@PathVariable Long id, Model model) {
		JsonResponse res = new JsonResponse();
		try {
			res.setStatus("success");
			pButtonInfraFunctionService.delete(id);
			res.setMessage("Funcion de boton eliminado!");
		} catch (Exception e) {
			Sentry.capture(e, "statusButton");
			res.setStatus("exception");
			res.setMessage("Error al eliminar el funcion de boton!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
}