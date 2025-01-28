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
import com.soin.sgrm.model.TypePetitionR4;
import com.soin.sgrm.model.pos.PTypeChangeR5;
import com.soin.sgrm.model.pos.PTypeChangeR5;
import com.soin.sgrm.response.JsonSheet;
import com.soin.sgrm.service.TypePetitionR4Service;
import com.soin.sgrm.service.TypePetitionService;
import com.soin.sgrm.service.pos.PTypeChangeR5Service;
import com.soin.sgrm.service.pos.PTypeChangeR5Service;
import com.soin.sgrm.utils.JsonResponse;
import com.soin.sgrm.utils.MyLevel;

@Controller
@RequestMapping("/admin/typeChangeR5")
public class TypeChangeR5Controller extends BaseController {
	public static final Logger logger = Logger.getLogger(TypeChangeR5Controller.class);


	
	@Autowired
	PTypeChangeR5Service ptypeChangeR5Service;
	
	private final Environment environment;

	@Autowired
	public TypeChangeR5Controller(Environment environment) {
		this.environment = environment;
	}

	public String profileActive() {
		String[] activeProfiles = environment.getActiveProfiles();
		for (String profile : activeProfiles) {
			return profile;
		}
		return "";
	}
	
	@RequestMapping(value = { "", "/" }, method = RequestMethod.GET)
	public String index(HttpServletRequest request, Locale locale, Model model, HttpSession session) {
		return "/admin/typePetitionR4/typePetitionR4";
	}

	@SuppressWarnings("rawtypes")
	@RequestMapping(value = { "/list" }, method = RequestMethod.GET)
	public @ResponseBody JsonSheet list(HttpServletRequest request, Locale locale, Model model) {
		
		try {
			
				JsonSheet<PTypeChangeR5> typeChange = new JsonSheet<>();
				typeChange.setData(ptypeChangeR5Service.findAll());
				return typeChange;
		
			
			
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	@RequestMapping(path = "", method = RequestMethod.POST)
	public @ResponseBody JsonResponse save(HttpServletRequest request, @RequestBody PTypeChangeR5 paddTypePetition) {
		JsonResponse res = new JsonResponse();
		try {
			res.setStatus("success");
			
				PTypeChangeR5 checkPetition=ptypeChangeR5Service.findByKey("code", paddTypePetition.getCode());
				if(checkPetition==null) {
					ptypeChangeR5Service.save(paddTypePetition);
					res.setMessage("Tipo cambio agregada!");
				}else {
					res.setStatus("error");
					res.setMessage("Error al agregar Tipo cambio codigo ya utilizado!");
				}
			
		} catch (Exception e) {
			Sentry.capture(e, "typePetitionR4");
			res.setStatus("error");
			res.setMessage("Error al agregar Tipo solicitud!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/", method = RequestMethod.PUT)
	public @ResponseBody JsonResponse update(HttpServletRequest request, @RequestBody PTypeChangeR5 puptTypePetition) {
		JsonResponse res = new JsonResponse();
		try {
			res.setStatus("success");
				PTypeChangeR5 petitionOld=ptypeChangeR5Service.findById(puptTypePetition.getId());
				PTypeChangeR5 checkPetition=ptypeChangeR5Service.findByKey("code",puptTypePetition.getCode() );
				if(checkPetition!=null&&checkPetition.getId()!=puptTypePetition.getId()) {
					res.setStatus("error");
					res.setMessage("Error al agregar Tipo solicitud codigo ya utilizado!");
				}else {
					ptypeChangeR5Service.update(puptTypePetition);
					res.setMessage("Tipo solicitud modificada!");
				}
			
			
			
		} catch (Exception e) {
			Sentry.capture(e, "typeChange");
			res.setStatus("error");
			res.setMessage("Error al modificar Tipo solicitud!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/{id}", method = RequestMethod.PUT)
	public @ResponseBody JsonResponse delete(@PathVariable Long id, Model model) {
		JsonResponse res = new JsonResponse();
		try {

				res.setStatus("success");
				ptypeChangeR5Service.delete(id);
						
			
		} catch (Exception e) {
			Sentry.capture(e, "typePetitionR4");
			res.setStatus("error");
			res.setMessage("Error al modificaar el Tipo solicitud!");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
}