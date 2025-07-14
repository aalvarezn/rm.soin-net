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
import com.soin.sgrm.model.pos.PProcess;
import com.soin.sgrm.response.JsonSheet;
import com.soin.sgrm.service.pos.PProcessService;
import com.soin.sgrm.utils.JsonResponse;
import com.soin.sgrm.utils.MyLevel;

@Controller
@RequestMapping("/admin/process")
public class ProcessController extends BaseController {
	public static final Logger logger = Logger.getLogger(PProcess.class);

	@Autowired
	PProcessService pProcessService;

	@RequestMapping(value = "/", method = RequestMethod.GET)
	public String index(HttpServletRequest request, Locale locale, Model model, HttpSession session) {

		model.addAttribute("process", pProcessService.findAll());
		model.addAttribute("processes", new PProcess());

		return "/admin/process/process";
	}

	@SuppressWarnings("rawtypes")
	@RequestMapping(value = { "/list" }, method = RequestMethod.GET)
	public @ResponseBody JsonSheet list(HttpServletRequest request, Locale locale, Model model) {
		JsonSheet<PProcess> process = new JsonSheet<>();
		try {

			process.setData(pProcessService.findAll());
			return process;

		} catch (Exception e) {
			Sentry.capture(e, "option");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}

		return null;
	}

	@RequestMapping(path = "", method = RequestMethod.POST)
	public @ResponseBody JsonResponse save(@RequestBody PProcess addProcess) {
		JsonResponse res = new JsonResponse();
		try {
			pProcessService.save(addProcess);
			res.setStatus("success");
			res.setMessage("¡Nuevo proceso creado!");
		} catch (Exception e) {
			Sentry.capture(e, "option");
			res.setStatus("error");
			res.setMessage("Error al crear el proceso");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/", method = RequestMethod.PUT)
	public @ResponseBody JsonResponse update(@RequestBody PProcess uptProcess) {
		JsonResponse res = new JsonResponse();
		try {
                PProcess process = pProcessService.findById(uptProcess.getId());

			if (process == null) {
				res.setStatus("error");
				res.setMessage("El proceso no existe.");
				return res;
			}
			pProcessService.update(uptProcess);
            
			res.setStatus("success");
			res.setMessage("¡Proceso actualizado correctamente!");
		} catch (Exception e) {
			Sentry.capture(e, "option");
			res.setStatus("error");
			res.setMessage("Error al actualizar el proceso.");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse delete(@PathVariable Long id) {
		JsonResponse res = new JsonResponse();
		try {
			PProcess process = pProcessService.findById(id);
			if (process == null) {
				res.setStatus("error");
				res.setMessage("El proceso con ID " + id + " no existe.");
				return res;
			}

			pProcessService.delete(id);
			res.setStatus("success");
			res.setMessage("¡El proceso se elimino correctamente!");
		} catch (Exception e) {
			Sentry.capture(e, "option");
			res.setStatus("error");
			res.setMessage("Error al eliminar el proceso.");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

}
