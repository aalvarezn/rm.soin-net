package com.soin.sgrm.controller;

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

import com.soin.sgrm.exception.Sentry;
import com.soin.sgrm.model.pos.PBaseSession;
import com.soin.sgrm.model.pos.PButtonInfraFunction;
import com.soin.sgrm.model.pos.PSystem;
import com.soin.sgrm.model.pos.PSystemInfo;
import com.soin.sgrm.model.pos.PUser;
import com.soin.sgrm.model.pos.PUserInfo;
import com.soin.sgrm.response.JsonSheet;
import com.soin.sgrm.service.pos.PBaseSessionService;
import com.soin.sgrm.service.pos.PButtonInfraFunctionService;
import com.soin.sgrm.service.pos.PSystemService;
import com.soin.sgrm.service.pos.PUserInfoService;
import com.soin.sgrm.utils.Constant;
import com.soin.sgrm.utils.JsonResponse;
import com.soin.sgrm.utils.MyLevel;



@Controller
@RequestMapping(value = "/management/baseSession")
public class BaseSessionController extends BaseController {

	@Autowired
	PBaseSessionService pBaseSessionService;
    
	@Autowired
	PSystemService pSystemService;
	
	@Autowired
	PUserInfoService pUserInfoService;

	public static final Logger logger = Logger.getLogger(BaseSessionController.class);

	@RequestMapping(value = "/", method = RequestMethod.GET)
	public String index(HttpServletRequest request, Locale locale, Model model, HttpSession session,
			RedirectAttributes redirectAttributes) {

		model.addAttribute("systems", pSystemService.list());
		model.addAttribute("system", new PSystem());
		model.addAttribute("users", pUserInfoService.list());
		model.addAttribute("user", new PUserInfo());
		
		return "/baseSession/baseSession";
	}

	@SuppressWarnings("rawtypes")
	@RequestMapping(value = { "/list" }, method = RequestMethod.GET)
	public @ResponseBody JsonSheet list(HttpServletRequest request, Locale locale, Model model) {

		try {

			JsonSheet<PBaseSession> baseSession = new JsonSheet<>();
			
			baseSession.setData(pBaseSessionService.findAll());
			return baseSession;

		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	@RequestMapping(path = "", method = RequestMethod.POST)
	public @ResponseBody JsonResponse save(HttpServletRequest request, @RequestBody PBaseSession addbaseSession) {
		JsonResponse res = new JsonResponse();
		try {
			PUser temp = null;
			Set<PUser> usersNews = new HashSet<>();
			for (Integer index : addbaseSession.getUsersId()) {
				temp = pUserInfoService.findUserById(index);
				if (temp != null)
					usersNews.add(temp);
			}
			addbaseSession.checkUsersExists(usersNews);
			PSystemInfo system = pSystemService.findById(addbaseSession.getSystemId());
			addbaseSession.setSystem(system);
			res.setStatus("success");
			pBaseSessionService.save(addbaseSession);
			res.setMessage("Nueva sesion creada!");
		} catch (Exception e) {
			Sentry.capture(e, "baseSession");
			res.setStatus("exception");
			res.setMessage("Error al crear la sesion");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/", method = RequestMethod.PUT)
	public @ResponseBody JsonResponse update(HttpServletRequest request, @RequestBody PBaseSession uptbaseSession) {
		JsonResponse res = new JsonResponse();
		try {
			PUser temp = null;
			Set<PUser> usersNews = new HashSet<>();
			for (Integer index : uptbaseSession.getUsersId()) {
				temp = pUserInfoService.findUserById(index);
				if (temp != null)
					usersNews.add(temp);
			}
			uptbaseSession.checkUsersExists(usersNews);
			PSystemInfo system = pSystemService.findById(uptbaseSession.getSystemId());
			uptbaseSession.setSystem(system);
			res.setStatus("success");
			pBaseSessionService.update(uptbaseSession);
			res.setMessage("Sesion actualizada");
		} catch (Exception e) {
			Sentry.capture(e, "baseSession");
			res.setStatus("exception");
			res.setMessage("Error al actualizar la sesion!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse delete(@PathVariable Long id, Model model) {
		JsonResponse res = new JsonResponse();
		try {
			res.setStatus("success");
			pBaseSessionService.delete(id);
			res.setMessage("Sesion Elimindada!");
		} catch (Exception e) {
			Sentry.capture(e, "baseSession");
			res.setStatus("exception");
			res.setMessage("Error al eliminar la sesion");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
}