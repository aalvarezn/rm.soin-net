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
import com.soin.sgrm.model.pos.PTypeUsers;
import com.soin.sgrm.response.JsonSheet;
import com.soin.sgrm.service.pos.PTypeUsersService;
import com.soin.sgrm.utils.JsonResponse;
import com.soin.sgrm.utils.MyLevel;

@Controller
@RequestMapping(value = "/managementInfra/userInventory")
public class UserInventoryController extends BaseController {

	@Autowired
	PTypeUsersService pTypeUsersService;

	private final Environment environment;
	
	@Autowired
	public UserInventoryController(Environment environment) {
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

		return "/catalogs/typeUsers";
	}

	@SuppressWarnings("rawtypes")
	@RequestMapping(value = { "/list" }, method = RequestMethod.GET)
	public @ResponseBody JsonSheet list(HttpServletRequest request, Locale locale, Model model) {

		try {

			JsonSheet<PTypeUsers> statusButton = new JsonSheet<>();
			
			statusButton.setData(pTypeUsersService.findAll());
			return statusButton;

		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	@RequestMapping(path = "", method = RequestMethod.POST)
	public @ResponseBody JsonResponse save(HttpServletRequest request, @RequestBody PTypeUsers addTypeLicense) {
		JsonResponse res = new JsonResponse();
		try {
			res.setStatus("success");
			pTypeUsersService.save(addTypeLicense);
			res.setMessage("Tipo de usuario agregado!");
		} catch (Exception e) {
			Sentry.capture(e, "typeUser");
			res.setStatus("exception");
			res.setMessage("Error al agregar tipo de usuario!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/", method = RequestMethod.PUT)
	public @ResponseBody JsonResponse update(HttpServletRequest request, @RequestBody PTypeUsers uptTypeLicense) {
		JsonResponse res = new JsonResponse();
		try {
			res.setStatus("success");
			pTypeUsersService.update(uptTypeLicense);
			res.setMessage("Tipo de usuario modificado!");
		} catch (Exception e) {
			Sentry.capture(e, "typeLicense");
			res.setStatus("exception");
			res.setMessage("Error al modificar tipo de usuario!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse delete(@PathVariable Long id, Model model) {
		JsonResponse res = new JsonResponse();
		try {
			res.setStatus("success");
			pTypeUsersService.delete(id);
			res.setMessage("Tipo de usuario eliminado!");
		} catch (Exception e) {
			Sentry.capture(e, "typeLicense");
			res.setStatus("exception");
			res.setMessage("Error al eliminar el tipo de usuario!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
}