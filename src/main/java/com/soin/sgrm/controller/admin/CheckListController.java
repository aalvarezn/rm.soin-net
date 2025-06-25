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
import com.soin.sgrm.model.pos.PCheckList;
import com.soin.sgrm.model.pos.PTypeVerification;
import com.soin.sgrm.response.JsonSheet;
import com.soin.sgrm.service.pos.PCheckListService;
import com.soin.sgrm.service.pos.PTypeVerificationService;
import com.soin.sgrm.utils.JsonResponse;
import com.soin.sgrm.utils.MyLevel;

@Controller
@RequestMapping("/admin/checkList")
public class CheckListController extends BaseController {

	@Autowired
	PCheckListService pCheckListService;

	@Autowired
	PTypeVerificationService pTypeVerificationService;

	public static final Logger logger = Logger.getLogger(CheckListController.class);

	@RequestMapping(value = { "/" }, method = RequestMethod.GET)
	public String index(HttpServletRequest request, Locale locale, Model model, HttpSession session) {
		model.addAttribute("checkList", pCheckListService.findAll());
		model.addAttribute("checkLists", new PCheckList());
		model.addAttribute("typeVerifications", pTypeVerificationService.findAll());
		return "admin/checkList/checkList";
	}

	@SuppressWarnings("rawtypes")
	@RequestMapping(value = { "/list" }, method = RequestMethod.GET)
	public @ResponseBody JsonSheet list(HttpServletRequest request, Locale locale, Model model) {
		JsonSheet<PCheckList> checkList = new JsonSheet<>();
		try {
			checkList.setData(pCheckListService.findAll());
			return checkList;
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	@RequestMapping(path = "", method = RequestMethod.POST)
	public @ResponseBody JsonResponse save(HttpServletRequest request, @RequestBody PCheckList addCheckList) {
		JsonResponse res = new JsonResponse();
		try {
			res.setStatus("Success");
			PTypeVerification type = pTypeVerificationService.findById(addCheckList.getIdType());
			if (type == null) {
				res.setStatus("error");
				res.setMessage(" no valida");
				return res;
			}
            addCheckList.setTypeVerification(type);
            pCheckListService.save(addCheckList);
            res.setStatus("success");
			res.setMessage("Se creó el checklist de manera correcta");

		} catch (Exception e) {
			Sentry.capture(e, "CheckList");
			res.setStatus("error");
			res.setMessage("Error al guardar la pregunta del checklist");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/", method = RequestMethod.PUT)
	public @ResponseBody JsonResponse update(HttpServletRequest request, @RequestBody PCheckList uptCheckList) {
		JsonResponse res = new JsonResponse();
		try {
			PCheckList checkListExist = pCheckListService.findById(uptCheckList.getId());
			if (checkListExist == null) {
				res.setStatus("erro");
				res.setMessage("No se pudo actualizar el Checklist");
				return res;
			}
			PTypeVerification type = pTypeVerificationService.findById(uptCheckList.getIdType()); 
			if (type == null) {
				res.setStatus("error");
				res.setMessage("Tipo de verificacion no válido");
				return res;
			}
			checkListExist.setDescQuestion(uptCheckList.getDescQuestion());
			checkListExist.setTypeVerification(type);
			pCheckListService.update(checkListExist);
			res.setStatus("success");
			res.setMessage("se actualizo el checklist con exito");

		} catch (Exception e) {
			Sentry.capture(e, "siges");
			res.setStatus("error");
			res.setMessage("Error al modificar checklist");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse delete(@PathVariable Long id, Model model) {
		JsonResponse res = new JsonResponse();
		try {
			PCheckList checklist = pCheckListService.findById(id);
			if (checklist == null) {
				res.setStatus("error");
				res.setMessage("La opción con ID " + id + " no existe.");
				return res;
			}

			pCheckListService.delete(id);
			res.setStatus("success");
			res.setMessage("Se elimino el checklist de manera correcta");

		} catch (Exception e) {
			Sentry.capture(e, "checkList");
			res.setStatus("error");
			res.setMessage("Error al eliminar el checklist");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
}
