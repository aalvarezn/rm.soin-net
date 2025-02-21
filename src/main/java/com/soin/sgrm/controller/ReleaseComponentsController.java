package com.soin.sgrm.controller;

import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.commons.io.FilenameUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.soin.sgrm.model.AttentionGroup;
import com.soin.sgrm.model.Component;
import com.soin.sgrm.model.ConfigurationItem;
import com.soin.sgrm.model.Dependency;
import com.soin.sgrm.model.ModifiedComponent;
import com.soin.sgrm.model.Release;
import com.soin.sgrm.model.ReleaseActionEdit;
import com.soin.sgrm.model.ReleaseEdit;
import com.soin.sgrm.model.ReleaseObject;
import com.soin.sgrm.model.ReleaseObjectEdit;
import com.soin.sgrm.model.ReleaseUser;
import com.soin.sgrm.model.System;
import com.soin.sgrm.model.TypeObject;
import com.soin.sgrm.model.corp.RMReleaseFile;
import com.soin.sgrm.model.pos.PAttentionGroup;
import com.soin.sgrm.model.pos.PComponent;
import com.soin.sgrm.model.pos.PConfigurationItem;
import com.soin.sgrm.model.pos.PDependency;
import com.soin.sgrm.model.pos.PModifiedComponent;
import com.soin.sgrm.model.pos.PRelease;
import com.soin.sgrm.model.pos.PReleaseActionEdit;
import com.soin.sgrm.model.pos.PReleaseEdit;
import com.soin.sgrm.model.pos.PReleaseObject;
import com.soin.sgrm.model.pos.PReleaseObjectEdit;
import com.soin.sgrm.model.pos.PReleaseUser;
import com.soin.sgrm.model.pos.PSystem;
import com.soin.sgrm.model.pos.PTypeObject;
import com.soin.sgrm.response.JsonSheet;
import com.soin.sgrm.service.ActionEnvironmentService;
import com.soin.sgrm.service.AmbientService;
import com.soin.sgrm.service.ConfigurationItemService;
import com.soin.sgrm.service.DependencyService;
import com.soin.sgrm.service.ModifiedComponentService;
import com.soin.sgrm.service.ReleaseObjectService;
import com.soin.sgrm.service.ReleaseService;
import com.soin.sgrm.service.TypeObjectService;
import com.soin.sgrm.service.corp.RMReleaseFileService;
import com.soin.sgrm.service.pos.PActionEnvironmentService;
import com.soin.sgrm.service.pos.PAmbientService;
import com.soin.sgrm.service.pos.PConfigurationItemService;
import com.soin.sgrm.service.pos.PDependencyService;
import com.soin.sgrm.service.pos.PModifiedComponentService;
import com.soin.sgrm.service.pos.PReleaseObjectService;
import com.soin.sgrm.service.pos.PReleaseService;
import com.soin.sgrm.service.pos.PTypeObjectService;
import com.soin.sgrm.utils.BulkLoad;
import com.soin.sgrm.utils.CommonUtils;
import com.soin.sgrm.utils.ItemObject;
import com.soin.sgrm.utils.JsonAutocomplete;
import com.soin.sgrm.utils.JsonResponse;
import com.soin.sgrm.utils.MyError;
import com.soin.sgrm.utils.MyLevel;
import com.google.common.collect.Sets;
import com.soin.sgrm.exception.Sentry;

@Controller
@RequestMapping("/release")
public class ReleaseComponentsController extends BaseController {

	public static final Logger logger = Logger.getLogger(ReleaseComponentsController.class);

	@Autowired
	private DependencyService dependencyService;
	@Autowired
	private ReleaseService releaseService;
	@Autowired
	private AmbientService ambientService;
	@Autowired
	private ModifiedComponentService modifiedComponentService;
	@Autowired
	private ReleaseObjectService releaseObjectService;
	@Autowired
	private ConfigurationItemService configurationItemService;
	@Autowired
	private ActionEnvironmentService actionEnvironmentService;
	@Autowired
	private TypeObjectService typeObjectService;
	@Autowired
	private RMReleaseFileService rmReleaseSerivce;
	
	@Autowired
	private PDependencyService pdependencyService;
	@Autowired
	private PReleaseService preleaseService;
	@Autowired
	private PAmbientService pambientService;
	@Autowired
	private PModifiedComponentService pmodifiedComponentService;
	@Autowired
	private PReleaseObjectService preleaseObjectService;
	@Autowired
	private PConfigurationItemService pconfigurationItemService;
	@Autowired
	private PActionEnvironmentService pactionEnvironmentService;
	@Autowired
	private PTypeObjectService ptypeObjectService;

	private final Environment environment;

	@Autowired
	public ReleaseComponentsController(Environment environment) {
		this.environment = environment;
	}

	public String profileActive() {
		String[] activeProfiles = environment.getActiveProfiles();
		for (String profile : activeProfiles) {
			return profile;
		}
		return "";
	}

	@RequestMapping(value = "/addReleaseAmbient", method = RequestMethod.POST)
	public @ResponseBody JsonResponse addReleaseAmbient(HttpServletRequest request, ModelMap model) {
		JsonResponse res = new JsonResponse();
		try {
			int release_id = Integer.parseInt(request.getParameter("release_id"));
			int ambient_id = Integer.parseInt(request.getParameter("ambient_id"));
			if(profileActive().equals("oracle")) {
				ambientService.addReleaseAmbient(release_id, ambient_id);
				
			}else if(profileActive().equals("postgres")) {
				pambientService.addReleaseAmbient(release_id, ambient_id);
			}
		
			res.setStatus("success");

		} catch (SQLException ex) {
			Sentry.capture(ex, "releaseComponent");
			res.setStatus("exception");
			res.setException("Problemas de conexión con la base de datos, favor intente más tarde.");
		} catch (Exception e) {
			Sentry.capture(e, "releaseComponent");
			res.setStatus("exception");
			res.setException("Error al agregar el ambiente: " + e.getMessage());
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/deleteReleaseAmbient/{release_id}/{ambient_id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse deleteReleaseAmbient(@PathVariable Integer release_id,
			@PathVariable Integer ambient_id, HttpServletRequest request, ModelMap model) {
		JsonResponse res = new JsonResponse();
		try {
			if(profileActive().equals("oracle")) {
				ambientService.deleteReleaseAmbient(release_id, ambient_id);
			}else if(profileActive().equals("postgres")) {
				pambientService.deleteReleaseAmbient(release_id, ambient_id);
			}
			
			res.setStatus("success");

		} catch (SQLException ex) {
			Sentry.capture(ex, "releaseComponent");
			res.setStatus("exception");
			res.setException("Problemas de conexión con la base de datos, favor intente más tarde.");
		} catch (Exception e) {
			Sentry.capture(e, "releaseComponent");
			res.setStatus("exception");
			res.setException("Error al eliminar el ambiente: " + e.getMessage());
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/addConfigurationItem/{id}", method = RequestMethod.POST)
	public @ResponseBody JsonResponse addReleaseObject(@PathVariable Integer id, HttpServletRequest request,
			@ModelAttribute("ItemObject") ItemObject rObj, ModelMap model) {
		JsonResponse res = new JsonResponse();

		try {
			if(profileActive().equals("oracle")) {
				Release release = releaseService.findReleaseById(id);

				if (release.existObject(rObj.getName(), Integer.parseInt(rObj.getObjectType()),
						Integer.parseInt(rObj.getObjectConfigurationItem()))) {
					res.setStatus("fail");
					res.setException("El objeto ya existe.");
					return res;
				}

				ReleaseObjectEdit rObjE = new ReleaseObjectEdit(rObj.getName(), rObj.getDescriptionItem(),
						rObj.getRevisionSVN(), release.getModule().getId());

				ConfigurationItem configurationItem = configurationItemService
						.findById(Integer.parseInt(rObj.getObjectConfigurationItem()));
				rObjE.setItemConfiguration(Integer.parseInt(rObj.getObjectConfigurationItem()));
				rObjE.setTypeObject(Integer.parseInt(rObj.getObjectType()));
				rObjE.setRevision_Date(CommonUtils.getSqlDate(rObj.getRevisionDate()));
				rObjE.setIsSql((configurationItem.getName().equalsIgnoreCase("Base Datos")) ? 1 : 0);

				ReleaseUser dependRelease = releaseObjectService.findReleaseToAddByObject(rObjE, release);
				ReleaseUser releaseUser = releaseService.findReleaseUserById(id);
				Dependency dependency = null;
				if (dependRelease != null) {
					dependency = new Dependency();
					dependency.setRelease(releaseUser);
					dependency.setTo_release(dependRelease);
					dependency.setMandatory(true);
					dependency.setIsFunctional(false);
					dependency.setId(release.getExistDependencyId(dependency));
					dependency = dependencyService.save(release, dependency);
				}
				rObjE = releaseObjectService.saveObject(rObjE, release);
				res.setStatus("success");
				res.setData(rObjE.getId() + "");
				res.setObj(dependRelease);
			}else if(profileActive().equals("postgres")) {
				PRelease release = preleaseService.findReleaseById(id);

				if (release.existObject(rObj.getName(), Integer.parseInt(rObj.getObjectType()),
						Integer.parseInt(rObj.getObjectConfigurationItem()))) {
					res.setStatus("fail");
					res.setException("El objeto ya existe.");
					return res;
				}

				PReleaseObjectEdit rObjE = new PReleaseObjectEdit(rObj.getName(), rObj.getDescriptionItem(),
						rObj.getRevisionSVN(), release.getModule().getId());

				PConfigurationItem configurationItem = pconfigurationItemService
						.findById(Integer.parseInt(rObj.getObjectConfigurationItem()));
				rObjE.setItemConfiguration(Integer.parseInt(rObj.getObjectConfigurationItem()));
				rObjE.setTypeObject(Integer.parseInt(rObj.getObjectType()));
				rObjE.setRevision_Date(CommonUtils.getSqlDate(rObj.getRevisionDate()));
				rObjE.setIsSql((configurationItem.getName().equalsIgnoreCase("Base Datos")) ? 1 : 0);

				PReleaseUser dependRelease = preleaseObjectService.findReleaseToAddByObject(rObjE, release);
				PReleaseUser releaseUser = preleaseService.findReleaseUserById(id);
				PDependency dependency = null;
				if (dependRelease != null) {
					dependency = new PDependency();
					dependency.setRelease(releaseUser);
					dependency.setTo_release(dependRelease);
					dependency.setMandatory(true);
					dependency.setIsFunctional(false);
					dependency.setId(release.getExistDependencyId(dependency));
					dependency = pdependencyService.save(release, dependency);
				}
				rObjE = preleaseObjectService.saveObject(rObjE, release);
				res.setStatus("success");
				res.setData(rObjE.getId() + "");
				res.setObj(dependRelease);
			}
	

		} catch (SQLException ex) {
			Sentry.capture(ex, "releaseComponent");
			res.setStatus("exception");
			res.setException("Problemas de conexión con la base de datos, favor intente más tarde.");
		} catch (Exception e) {
			Sentry.capture(e, "releaseComponent");
			res.setStatus("exception");
			res.setException("Error al agregar objeto: " + e.getMessage());
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}
	
	/**
	 * Elimina todos los objetos y dependencias asociadas a un release especifico.
	 * 
	 * Esta función se encarga de eliminar tanto las dependencias directas como los objetos 
	 * asociados al release indicado por su ID. Dependiendo de la base de datos activa (Oracle o PostgreSQL), 
	 * Si no existen objetos asociados al release, se evita eliminarlo. Además, si el contador de objetos 
	 * es cero, no se permite proceder con la eliminación.
	 * 
	 * @author Christopher Ávila Castillo
	 * @version 1.0
	 * @since 20-12-2024
	 * 
	 * @param releaseId, El ID del release cuya configuración será eliminada.
	 * @return JsonResponse Un objeto que contiene el estado de la operación y cualquier excepción ocurrida.
	 * @throws SQLException Si ocurre un error al acceder a la base de datos al buscar o eliminar objetos y dependencias.
	 * @throws Exception Si ocurre un error general durante el proceso de eliminación.
	 */
	@RequestMapping(value = "/deleteAllConfigurationItems/{releaseId}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse deleteAllConfigurationItems(@PathVariable Integer releaseId) {
	    JsonResponse res = new JsonResponse();
	    try {
	        if (profileActive().equals("oracle")) {
	            Boolean anotherDep = false;
	            Release release = releaseService.findReleaseById(releaseId);
	            if (release == null) {
	                res.setStatus("fail");
	                res.setException("La release no existe.");
	                return res;
	            }

	            
	            for (Dependency dependency : release.getDependencies()) {
	                dependencyService.delete(dependency);  
	            }
	            List<ReleaseObject> objects = new ArrayList<>(release.getObjects());
	            
	            for (ReleaseObject object : objects) {
	                ReleaseUser releaseDependency = releaseObjectService.findReleaseToDeleteByObject(release, object);

	               
	                ArrayList<ReleaseObject> remainingObjects = new ArrayList<>(objects);
	                remainingObjects.remove(object);

	                List<Object[]> list = null;
	                if (releaseDependency != null) {
	                    list = releaseObjectService.findCoDependencies(remainingObjects, releaseDependency);
	                }

	                
	                if (list != null) {
	                    anotherDep = existAnotherDependency(list, releaseDependency);
	                }
	                if (!anotherDep) {
	                    Dependency toDelete = null;
	                    if (releaseDependency != null) {
	                        for (Dependency item : release.getDependencies()) {
	                            if (releaseDependency.getReleaseNumber().equals(item.getTo_release().getReleaseNumber())) {
	                                toDelete = (item.getMandatory() && !item.getIsFunctional()) ? item : null;
	                            }
	                        }
	                    }
	                    if (toDelete != null) {
	                        dependencyService.delete(toDelete);  
	                        res.setObj(releaseDependency);  
	                    }
	                }

	               
	                releaseObjectService.deleteObject(releaseId, object);
	            }

	        } else if (profileActive().equals("postgres")) {
	            Boolean anotherDep = false;
	            PRelease release = preleaseService.findReleaseById(releaseId);
	            if (release == null) {
	                res.setStatus("fail");
	                res.setException("La release no existe.");
	                return res;
	            }

	            
	            for (PDependency dependency : release.getDependencies()) {
	                pdependencyService.delete(dependency);  
	            }

	            
	            List<PReleaseObject> objects = new ArrayList<>(release.getObjects());
	            
	            for (PReleaseObject object : objects) {
	                PReleaseUser releaseDependency = preleaseObjectService.findReleaseToDeleteByObject(release, object);

	         
	                ArrayList<PReleaseObject> remainingObjects = new ArrayList<>(objects);
	                remainingObjects.remove(object);

	                List<Object[]> list = null;
	                if (releaseDependency != null) {
	                    list = preleaseObjectService.findCoDependencies(remainingObjects, releaseDependency);
	                }

	               
	                if (list != null) {
	                    anotherDep = existAnotherDependency(list, releaseDependency);
	                }

	             
	                if (!anotherDep) {
	                    PDependency toDelete = null;
	                    if (releaseDependency != null) {
	                        for (PDependency item : release.getDependencies()) {
	                            if (releaseDependency.getReleaseNumber().equals(item.getTo_release().getReleaseNumber())) {
	                                toDelete = (item.getMandatory() && !item.getIsFunctional()) ? item : null;
	                            }
	                        }
	                    }
	                    if (toDelete != null) {
	                        pdependencyService.delete(toDelete);  
	                        res.setObj(releaseDependency);  
	                    }
	                }

	                
	                preleaseObjectService.deleteObject(releaseId, object);
	            }
	        }

	        res.setStatus("success");

	    } catch (SQLException ex) {
	        Sentry.capture(ex, "releaseComponent");
	        res.setStatus("exception");
	        res.setException("Problemas de conexión con la base de datos, favor intente más tarde.");
	    } catch (Exception e) {
	        Sentry.capture(e, "releaseComponent");
	        res.setStatus("exception");
	        res.setException("Error al eliminar los objetos: " + e.getMessage());
	        logger.log(MyLevel.RELEASE_ERROR, e.toString());
	    }

	    return res;
	}


	@RequestMapping(value = "/deleteConfigurationItem/{releaseId}/{objectId}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse deleteFileUpload(@PathVariable Integer releaseId,
			@PathVariable Integer objectId) {
		JsonResponse res = new JsonResponse();

		try {
			
			if(profileActive().equals("oracle")) {
				Boolean anotherDep = false;
				Release release = releaseService.findReleaseById(releaseId);
				ReleaseObject object = release.getObjectById(objectId);
				if (object == null) { 
					res.setStatus("fail");
					res.setException("El objeto seleccionado no existe.");
					return res;
				}

				ReleaseUser releaseDependency = releaseObjectService.findReleaseToDeleteByObject(release, object);

				// verificar las dependencias de los otros objetos
				ArrayList<ReleaseObject> objects = new ArrayList<ReleaseObject>(release.getObjects());
				objects.remove(object);

				List<Object[]> list = null;
				if (releaseDependency != null) {
					list = releaseObjectService.findCoDependencies(objects, releaseDependency);
				}

				if (list != null) {
					anotherDep = existAnotherDependency(list, releaseDependency);
				}

				if (!anotherDep) { 
					Dependency toDelete = null;
					if (releaseDependency != null) {
						for (Dependency item : release.getDependencies()) {
							if (releaseDependency.getReleaseNumber().equals(item.getTo_release().getReleaseNumber())) {
								toDelete = (item.getMandatory() && !item.getIsFunctional()) ? item : null;
							}
						}
					}
					if (toDelete != null) {
						dependencyService.delete(toDelete);
						res.setObj(releaseDependency);
					}
				}
				releaseObjectService.deleteObject(releaseId, object);
			}else if(profileActive().equals("postgres")) {
				Boolean anotherDep = false;
				PRelease release = preleaseService.findReleaseById(releaseId);
				PReleaseObject object = release.getObjectById(objectId);
				if (object == null) { 
					res.setStatus("fail");
					res.setException("El objeto seleccionado no existe.");
					return res;
				}

				PReleaseUser releaseDependency = preleaseObjectService.findReleaseToDeleteByObject(release, object);

				
				ArrayList<PReleaseObject> objects = new ArrayList<PReleaseObject>(release.getObjects());
				objects.remove(object);

				List<Object[]> list = null;
				if (releaseDependency != null) {
					list = preleaseObjectService.findCoDependencies(objects, releaseDependency);
				}

				if (list != null) {
					anotherDep = existAnotherDependency(list, releaseDependency);
				}

				if (!anotherDep) {
					PDependency toDelete = null;
					if (releaseDependency != null) {
						for (PDependency item : release.getDependencies()) {
							if (releaseDependency.getReleaseNumber().equals(item.getTo_release().getReleaseNumber())) {
								toDelete = (item.getMandatory() && !item.getIsFunctional()) ? item : null;
							}
						}
					}
					if (toDelete != null) {
						pdependencyService.delete(toDelete);
						res.setObj(releaseDependency);
					}
				}
				preleaseObjectService.deleteObject(releaseId, object);
			}
			
			res.setStatus("success");

		} catch (SQLException ex) {
			Sentry.capture(ex, "releaseComponent");
			res.setStatus("exception");
			res.setException("Problemas de conexión con la base de datos, favor intente más tarde.");
		} catch (Exception e) {
			Sentry.capture(e, "releaseComponent");
			res.setStatus("exception");
			res.setException("Error al eliminar el objeto: " + e.getMessage());
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/releaseAutoComplete-{search}-{release_id}", method = RequestMethod.GET)
	public @ResponseBody List<JsonAutocomplete> requestAutoComplete(@PathVariable String search,
			@PathVariable String release_id, HttpServletRequest request, Locale locale, Model model,
			HttpSession session) {
		List<JsonAutocomplete> listAutoComplete = new ArrayList<JsonAutocomplete>();
		try {
			
			if(profileActive().equals("oracle")) {
				List<ReleaseUser> list = releaseService.list(search, release_id);

				for (int i = 0; i < list.size(); i++) {
					listAutoComplete.add(new JsonAutocomplete(list.get(i).getId() + "", list.get(i).getReleaseNumber(),
							list.get(i).getReleaseNumber() + ": " + list.get(i).getDescription()));
				}
			}else if(profileActive().equals("postgres")) {
				List<PReleaseUser> list = preleaseService.list(search, release_id);

				for (int i = 0; i < list.size(); i++) {
					listAutoComplete.add(new JsonAutocomplete(list.get(i).getId() + "", list.get(i).getReleaseNumber(),
							list.get(i).getReleaseNumber() + ": " + list.get(i).getDescription()));
				}
			}
			

		} catch (SQLException ex) {
			Sentry.capture(ex, "releaseComponent");
			logger.log(MyLevel.RELEASE_ERROR, ex.toString());
		} catch (Exception e) {
			Sentry.capture(e, "releaseComponent");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return listAutoComplete;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@RequestMapping(value = "/modifiedComponentAutoComplete", method = RequestMethod.GET)
	public @ResponseBody List<JsonAutocomplete> modifiedComponentAutoComplete(HttpServletRequest request, Locale locale,
			Model model, HttpSession session) {
		List<JsonAutocomplete> listAutoComplete = new ArrayList();
		try {
			if(profileActive().equals("oracle")) {
				List<ModifiedComponent> list = modifiedComponentService.list();
				for (int i = 0; i < list.size(); i++) {
					listAutoComplete.add(
							new JsonAutocomplete(list.get(i).getId() + "", list.get(i).getName(), list.get(i).getName()));
				}
			}else if(profileActive().equals("postgres")) {
				List<PModifiedComponent> list = pmodifiedComponentService.list();
				for (int i = 0; i < list.size(); i++) {
					listAutoComplete.add(
							new JsonAutocomplete(list.get(i).getId() + "", list.get(i).getName(), list.get(i).getName()));
				}
			}

			return listAutoComplete;
		} catch (SQLException ex) {
			Sentry.capture(ex, "releaseComponent");
			logger.log(MyLevel.RELEASE_ERROR, ex.toString());
		} catch (Exception e) {
			Sentry.capture(e, "releaseComponent");
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return null;
	}

	@RequestMapping(value = "/addReleaseEnvironmentAction/{release_id}", method = RequestMethod.POST)
	public @ResponseBody JsonResponse addReleaseEnvironmentAction(@PathVariable Integer release_id,
			HttpServletRequest request, @ModelAttribute("ReleaseActionEdit") ReleaseActionEdit action, ModelMap model) {
		JsonResponse res = new JsonResponse();
		try {
			if(profileActive().equals("oracle")) {
				action = actionEnvironmentService.addReleaseAction(action, release_id);
				res.setData(action.getId() + "");
			}else if(profileActive().equals("postgres")) {
				PReleaseActionEdit paction=new PReleaseActionEdit();
				paction.setAction(action.getAction());
				paction.setEnvironment(action.getEnvironment());
				paction.setObservation(action.getObservation());
				paction.setTime(action.getTime());
				paction = pactionEnvironmentService.addReleaseAction(paction, release_id);
				res.setData(paction.getId() + "");
			}
			
			res.setStatus("success");
		} catch (SQLException ex) {
			Sentry.capture(ex, "releaseComponent");
			res.setStatus("exception");
			res.setException("Problemas de conexión con la base de datos, favor intente más tarde.");
		} catch (Exception e) {
			Sentry.capture(e, "releaseComponent");
			res.setStatus("exception");
			res.setException("Error al agregar la acción: " + e.getMessage());
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/deleteReleaseEnvironmentAction/{release_id}/{action_id}", method = RequestMethod.DELETE)
	public @ResponseBody JsonResponse deleteReleaseEnvironmentAction(@PathVariable Integer release_id,
			@PathVariable Integer action_id, HttpServletRequest request, ModelMap model) {
		JsonResponse res = new JsonResponse();
		try {
			if(profileActive().equals("oracle")) {
				actionEnvironmentService.deleteReleaseDependency(action_id, release_id);
			}else if(profileActive().equals("postgres")) {
				pactionEnvironmentService.deleteReleaseDependency(action_id, release_id);
			}
			
			res.setStatus("success");
		} catch (SQLException ex) {
			Sentry.capture(ex, "releaseComponent");
			res.setStatus("exception");
			res.setException("Problemas de conexión con la base de datos, favor intente más tarde.");
		} catch (Exception e) {
			Sentry.capture(e, "releaseComponent");
			res.setStatus("exception");
			res.setException("Error al eliminar la acción: " + e.getMessage());
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/uploadCSV/{id}", method = RequestMethod.POST)
	public @ResponseBody JsonResponse requestAutoComplete(@PathVariable Integer id, HttpServletRequest request,
			Locale locale, Model model, HttpSession session) {
		JsonResponse res = new JsonResponse();
		try {
			
			if(profileActive().equals("oracle")) {
				ReleaseEdit release = releaseService.findEditById(id);
				List<ConfigurationItem> configurationItemList = configurationItemService
						.listBySystem(release.getSystem().getId());
				List<TypeObject> typeObjectList = typeObjectService.listBySystem(release.getSystem().getId());
				ArrayList<MyError> errors = new ArrayList<MyError>();
				boolean isEmpty = false;
				String[] lines = null;
				String[] line = null;
				String infoErrors = "";
				BulkLoad bl = new BulkLoad();
				String csvLines = request.getParameter("csv");
				res.setData(csvLines);
				lines = csvLines.split("\n");
				Map<String, Integer> duplicates = new HashMap<String, Integer>();
				for (int i = 0; i < lines.length; i++) {
					if (duplicates.containsKey(lines[i].split(",")[0])) {
						duplicates.put(lines[i].split(",")[0], duplicates.get(lines[i].split(",")[0]) + 1);
					} else {
						duplicates.put(lines[i].split(",")[0], 1);
					}
				}
				for (Map.Entry<String, Integer> entry : duplicates.entrySet()) {
					if (entry.getValue() > 1)
						errors.add(new MyError("Elemento " + entry.getKey(), " repetido"));
				}
				for (int i = 0; i < lines.length; i++) {
					if (lines[i].split(",").length != 6) {
						errors.add(new MyError("Linea# " + (i + 1), "No cumple formato"));
					} else {
						line = lines[i].split(",");
						isEmpty = false;
						for (String field : line) {
							if (field.trim().equals(""))
								isEmpty = true;
						}
						if (isEmpty)
							errors.add(new MyError("Linea# " + (i + 1), "Tiene campos en blanco"));
						else
							validLine(errors, line, i, release, configurationItemList, typeObjectList);
					}
				}
				if (errors.size() != 0) {
					res.setStatus("fail");
					for (MyError error : errors) {
						infoErrors += error.getKey() + " " + error.getMessage() + "<br>";
					}
					res.setException(infoErrors);
					res.setErrors(errors);
					return res;
				}

				ArrayList<ReleaseObjectEdit> objects = createObjects(csvLines, release, configurationItemList,
						typeObjectList);
				List<Object[]> list = releaseObjectService.findReleaseToAddByObjectList(objects, release);

				ReleaseUser releaseFrom = releaseService.findReleaseUserById(id);
				ArrayList<Dependency> dependencies = new ArrayList<Dependency>();
				Dependency dependency = null;
				ReleaseUser releaseTo = null;
				if (list != null) {
					for (Object[] obj : list) {
						if (!release.existDependency((Integer) obj[0])) {
							releaseTo = new ReleaseUser();
							releaseTo.setId((Integer) obj[0]);
							releaseTo.setReleaseNumber((String) obj[1]);

							dependency = new Dependency();
							dependency.setRelease(releaseFrom);
							dependency.setTo_release(releaseTo);
							dependency.setMandatory(true);
							dependency.setIsFunctional(false);
							dependency.setId(0);
							dependencies.add(dependency);
						}
					}
				}

				if (dependencies.size() != 0) {
					dependencies = dependencyService.save(release, dependencies);
					bl.setDependencies(dependencies);
				}

				objects = releaseService.saveReleaseObjects(release.getId(), objects);
				bl.setDependencies(dependencies);
				bl.setObjects(objects);
				res.setObj(bl);
			}else if(profileActive().equals("postgres")) {
				PReleaseEdit release = preleaseService.findEditById(id);
				List<PConfigurationItem> configurationItemList = pconfigurationItemService
						.listBySystem(release.getSystem().getId());
				List<PTypeObject> typeObjectList = ptypeObjectService.listBySystem(release.getSystem().getId());
				ArrayList<MyError> errors = new ArrayList<MyError>();
				boolean isEmpty = false;
				String[] lines = null;
				String[] line = null;
				String infoErrors = "";
				BulkLoad bl = new BulkLoad();
				String csvLines = request.getParameter("csv");
				res.setData(csvLines);
				lines = csvLines.split("\n");
				Map<String, Integer> duplicates = new HashMap<String, Integer>();
				for (int i = 0; i < lines.length; i++) {
					if (duplicates.containsKey(lines[i].split(",")[0])) {
						duplicates.put(lines[i].split(",")[0], duplicates.get(lines[i].split(",")[0]) + 1);
					} else {
						duplicates.put(lines[i].split(",")[0], 1);
					}
				}
				for (Map.Entry<String, Integer> entry : duplicates.entrySet()) {
					if (entry.getValue() > 1)
						errors.add(new MyError("Elemento " + entry.getKey(), " repetido"));
				}
				for (int i = 0; i < lines.length; i++) {
					if (lines[i].split(",").length != 6) {
						errors.add(new MyError("Linea# " + (i + 1), "No cumple formato"));
					} else {
						line = lines[i].split(",");
						isEmpty = false;
						for (String field : line) {
							if (field.trim().equals(""))
								isEmpty = true;
						}
						if (isEmpty)
							errors.add(new MyError("Linea# " + (i + 1), "Tiene campos en blanco"));
						else
							validLine(errors, line, i, release, configurationItemList, typeObjectList);
					}
				}
				if (errors.size() != 0) {
					res.setStatus("fail");
					for (MyError error : errors) {
						infoErrors += error.getKey() + " " + error.getMessage() + "<br>";
					}
					res.setException(infoErrors);
					res.setErrors(errors);
					return res;
				}

				ArrayList<PReleaseObjectEdit> objects = createObjects(csvLines, release, configurationItemList,
						typeObjectList);
				List<Object[]> list = preleaseObjectService.findReleaseToAddByObjectList(objects, release);

				PReleaseUser releaseFrom = preleaseService.findReleaseUserById(id);
				ArrayList<PDependency> dependencies = new ArrayList<PDependency>();
				PDependency dependency = null;
				PReleaseUser releaseTo = null;
				if (list != null) {
					for (Object[] obj : list) {
						if (!release.existDependency((Integer) obj[0])) {
							releaseTo = new PReleaseUser();
							releaseTo.setId((Integer) obj[0]);
							releaseTo.setReleaseNumber((String) obj[1]);

							dependency = new PDependency();
							dependency.setRelease(releaseFrom);
							dependency.setTo_release(releaseTo);
							dependency.setMandatory(true);
							dependency.setIsFunctional(false);
							dependency.setId(0);
							dependencies.add(dependency);
						}
					}
				}

				if (dependencies.size() != 0) {
					dependencies = pdependencyService.save(release, dependencies);
					bl.setDependencies(dependencies);
				}

				objects = preleaseService.saveReleaseObjects(release.getId(), objects);
				bl.setDependencies(dependencies);
				bl.setObjects(objects);
				res.setObj(bl);
			}

			res.setStatus("success");
		} catch (SQLException ex) {
			Sentry.capture(ex, "releaseCSV");
			res.setStatus("exception");
			res.setException("Problemas de conexión con la base de datos, favor intente más tarde.");
		} catch (Exception e) {
			Sentry.capture(e, "releaseCSV");
			res.setStatus("exception");
			res.setException("Error al cargar csv: " + e);
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	@RequestMapping(value = "/synchronize/{id}", method = RequestMethod.POST)
	public @ResponseBody JsonResponse synchronize(@PathVariable Integer id, HttpServletRequest request,
			ModelMap model) {
		JsonResponse res = new JsonResponse();
		try {
			if(profileActive().equals("oracle")) {
				ReleaseEdit release = releaseService.findEditById(id);
				List<RMReleaseFile> list = rmReleaseSerivce.listByRelease(release);
				ReleaseObjectEdit obj = null;
				ArrayList<ReleaseObjectEdit> objects = new ArrayList<ReleaseObjectEdit>();
				ConfigurationItem configurationItem = null;
				TypeObject type = null;
				BulkLoad bl = new BulkLoad();
				if (list.size() != 0) {
					
					Set<ReleaseObject> listObjects=release.getReleaseObjects();
					
					for(ReleaseObject object:listObjects) {
						releaseObjectService.deleteObject(release.getId(),object);
					}
					List<ReleaseObject> listEmpty=new ArrayList<ReleaseObject>(); 
					release.setReleaseObjects(Sets.newHashSet(listEmpty));
					Set<Dependency>dependenciesDelete=release.getDependencies();
					for(Dependency dependencyDelete:dependenciesDelete) {
						dependencyService.delete(dependencyDelete);
					}
					List<Dependency> listDependencyEmpty=new ArrayList<Dependency>(); 
					release.setDependencies(Sets.newHashSet(listDependencyEmpty));
					for (RMReleaseFile rmReleaseFile : list) {
						obj = new ReleaseObjectEdit(rmReleaseFile.getFilename(), rmReleaseFile.getFilename(),
								rmReleaseFile.getRevision() + "", release.getModule_id());
						if (!release.existObject(obj)) {
							type = getTypeObjectSincronice(rmReleaseFile, release);
							configurationItem = getConfigurationItemSincronice(rmReleaseFile, release);
							obj.setTypeObject(type.getId());
							obj.setItemConfiguration(configurationItem.getId());
							obj.setModuleId(release.getModule_id());
							Date pruebaFecha=CommonUtils.getSqlDateNew(CommonUtils.getSystemDate().toLowerCase());
							obj.setRevision_Date(pruebaFecha);
							obj.setIsSql((configurationItem.getName().equalsIgnoreCase("Base Datos")) ? 1 : 0);
							objects.add(obj);
						}

					}
				} else {
					res.setStatus("success");
					res.setData("No hay objeto a sincronizar!.");
					return res;
				}
				List<Object[]> listObj = new ArrayList<Object[]>();
				if (objects.size() != 0)
					listObj = releaseObjectService.findReleaseToAddByObjectList(objects, release);

				ReleaseUser releaseFrom = releaseService.findReleaseUserById(id);
				ArrayList<Dependency> dependencies = new ArrayList<Dependency>();
				Dependency dependency = null;
				ReleaseUser releaseTo = null;
				for (Object[] object : listObj) {
					if (!release.existDependency((Integer) object[0])) {
						releaseTo = new ReleaseUser();
						releaseTo.setId((Integer) object[0]);
						releaseTo.setReleaseNumber((String) object[1]);

						dependency = new Dependency();
						dependency.setRelease(releaseFrom);
						dependency.setTo_release(releaseTo);
						dependency.setMandatory(true);
						dependency.setIsFunctional(false);
						dependency.setId(0);
						dependencies.add(dependency);
					}
				}

				if (dependencies.size() != 0) {
					dependencies = dependencyService.save(release, dependencies);
					bl.setDependencies(dependencies);
				}
				if (objects.size() != 0)
					objects = releaseService.saveReleaseObjects(release.getId(), objects);
				bl.setDependencies(dependencies);
				bl.setObjects(objects);
				res.setObj(bl);
			}else if(profileActive().equals("postgres")) {
				PReleaseEdit release = preleaseService.findEditById(id);
				List<RMReleaseFile> list = rmReleaseSerivce.listByRelease(release);
				PReleaseObjectEdit obj = null;
				ArrayList<PReleaseObjectEdit> objects = new ArrayList<PReleaseObjectEdit>();
				PConfigurationItem configurationItem = null;
				PTypeObject type = null;
				BulkLoad bl = new BulkLoad();
				if (list.size() != 0) {
					
					Set<PReleaseObject> listObjects=release.getReleaseObjects();
					
					for(PReleaseObject object:listObjects) {
						preleaseObjectService.deleteObject(release.getId(),object);
					}
					List<PReleaseObject> listEmpty=new ArrayList<PReleaseObject>(); 
					release.setReleaseObjects(Sets.newHashSet(listEmpty));
					Set<PDependency>dependenciesDelete=release.getDependencies();
					for(PDependency dependencyDelete:dependenciesDelete) {
						pdependencyService.delete(dependencyDelete);
					}
					List<PDependency> listDependencyEmpty=new ArrayList<PDependency>(); 
					release.setDependencies(Sets.newHashSet(listDependencyEmpty));
					for (RMReleaseFile rmReleaseFile : list) {
						obj = new PReleaseObjectEdit(rmReleaseFile.getFilename(), rmReleaseFile.getFilename(),
								rmReleaseFile.getRevision() + "", release.getModule_id());
						if (!release.existObject(obj)) {
							type = getTypeObjectSincronice(rmReleaseFile, release);
							configurationItem = getConfigurationItemSincronice(rmReleaseFile, release);
							obj.setTypeObject(type.getId());
							obj.setItemConfiguration(configurationItem.getId());
							obj.setModuleId(release.getModule_id());
							Date pruebaFecha=CommonUtils.getSqlDateNew(CommonUtils.getSystemDate().toLowerCase());
							obj.setRevision_Date(pruebaFecha);
							obj.setIsSql((configurationItem.getName().equalsIgnoreCase("Base Datos")) ? 1 : 0);
							objects.add(obj);
						}
					}
				} else {
					res.setStatus("success");
					res.setData("No hay objeto a sincronizar!.");
					return res;
				}
				List<Object[]> listObj = new ArrayList<Object[]>();
				if (objects.size() != 0)
					listObj = preleaseObjectService.findReleaseToAddByObjectList(objects, release);

				PReleaseUser releaseFrom = preleaseService.findReleaseUserById(id);
				ArrayList<PDependency> dependencies = new ArrayList<PDependency>();
				PDependency dependency = null;
				PReleaseUser releaseTo = null;
				for (Object[] object : listObj) {
					if (!release.existDependency((Integer) object[0])) {
						releaseTo = new PReleaseUser();
						releaseTo.setId((Integer) object[0]);
						releaseTo.setReleaseNumber((String) object[1]);

						dependency = new PDependency();
						dependency.setRelease(releaseFrom);
						dependency.setTo_release(releaseTo);
						dependency.setMandatory(true);
						dependency.setIsFunctional(false);
						dependency.setId(0);
						dependencies.add(dependency);
					}
				}

				if (dependencies.size() != 0) {
					dependencies = pdependencyService.save(release, dependencies);
					bl.setDependencies(dependencies);
				}
				if (objects.size() != 0)
					objects = preleaseService.saveReleaseObjects(release.getId(), objects);
				bl.setDependencies(dependencies);
				bl.setObjects(objects);
				res.setObj(bl);
			}
			
			
			res.setStatus("success");
		} catch (SQLException ex) {
			Sentry.capture(ex, "releaseComponent");
			res.setStatus("exception");
			res.setException("Problemas de conexión con la base de datos, favor intente más tarde.");
		} catch (Exception e) {
			Sentry.capture(e, "releaseComponent");
			res.setStatus("exception");
			res.setException("Error al sincronizar los objetos: " + e.getMessage());
			logger.log(MyLevel.RELEASE_ERROR, e.toString());
		}
		return res;
	}

	public ConfigurationItem getConfigurationItemSincronice(RMReleaseFile rmReleaseFile, ReleaseEdit release) {
		ConfigurationItem confItem = null;
		if (FilenameUtils.getExtension(rmReleaseFile.getFilename()).equalsIgnoreCase("SQL")) {
			confItem = configurationItemService.findByName("Base Datos", release.getSystem().getId());
		} else {
			confItem = configurationItemService.findByName("Objeto", release.getSystem().getId());
		}
		return confItem;
	}
	
	public PConfigurationItem getConfigurationItemSincronice(RMReleaseFile rmReleaseFile, PReleaseEdit release) {
		PConfigurationItem confItem = null;
		if (FilenameUtils.getExtension(rmReleaseFile.getFilename()).equalsIgnoreCase("SQL")) {
			confItem = pconfigurationItemService.findByName("Base Datos", release.getSystem().getId());
		} else {
			confItem = pconfigurationItemService.findByName("Objeto", release.getSystem().getId());
		}
		return confItem;
	}

	public TypeObject getTypeObjectSincronice(RMReleaseFile rmReleaseFile, ReleaseEdit release) {
		TypeObject type = null;
		if (FilenameUtils.getExtension(rmReleaseFile.getFilename()).equals("")) {
			// Si no hay extension se busca solo por nombre
			if (!FilenameUtils.getBaseName(rmReleaseFile.getFilename()).equals("")) {
				type = typeObjectService.findByName(FilenameUtils.getBaseName(rmReleaseFile.getFilename()),
						release.getSystem().getId());
			}

		} else {
			type = typeObjectService.findByName(FilenameUtils.getBaseName(rmReleaseFile.getFilename()),
					(FilenameUtils.getExtension(rmReleaseFile.getFilename())), release.getSystem().getId());
		}

		if (type == null) {
			type = typeObjectService.findByName("Objeto", release.getSystem().getId());
		}

		if (type == null) {
			type = new TypeObject();
			type.setName("Objeto");
			type.setExtension(".");
			type.setSystem(release.getSystem());
			type.setDescription("Objeto");
			type = typeObjectService.save(type);
		}
		return type;
	}
	public PTypeObject getTypeObjectSincronice(RMReleaseFile rmReleaseFile, PReleaseEdit release) {
		PTypeObject type = null;
		if (FilenameUtils.getExtension(rmReleaseFile.getFilename()).equals("")) {
			// Si no hay extension se busca solo por nombre
			if (!FilenameUtils.getBaseName(rmReleaseFile.getFilename()).equals("")) {
				type = ptypeObjectService.findByName(FilenameUtils.getBaseName(rmReleaseFile.getFilename()),
						release.getSystem().getId());
			}

		} else {
			type = ptypeObjectService.findByName(FilenameUtils.getBaseName(rmReleaseFile.getFilename()),
					(FilenameUtils.getExtension(rmReleaseFile.getFilename())), release.getSystem().getId());
		}

		if (type == null) {
			type = ptypeObjectService.findByName("Objeto", release.getSystem().getId());
		}

		if (type == null) {
			type = new PTypeObject();
			type.setName("Objeto");
			type.setExtension(".");
			type.setSystem(release.getSystem());
			type.setDescription("Objeto");
			type = ptypeObjectService.save(type);
		}
		return type;
	}

	public ArrayList<ReleaseObjectEdit> createObjects(String csv, ReleaseEdit release,
			List<ConfigurationItem> configurationItemList, List<TypeObject> typeObjectList) throws Exception {

		ArrayList<ReleaseObjectEdit> objects = new ArrayList<ReleaseObjectEdit>();
		String[] lines = csv.split("\n");
		ReleaseObjectEdit object = null;
		for (int i = 0; i < lines.length; i++) { // line
			object = new ReleaseObjectEdit();
			object.setName(lines[i].split(",")[0]); // name
			object.setDescription(lines[i].split(",")[1]); // description
			object.setRevision_SVN(lines[i].split(",")[2]); // Revision_SVN
			object.setRevision_Date(CommonUtils.getSqlDate(lines[i].split(",")[3])); // Timestamp

			for (ConfigurationItem confItem : configurationItemList) {
				if ((lines[i].split(",")[4]).equals(confItem.getName())) {
					object.setItemConfiguration(confItem.getId());
				}
			}
			for (TypeObject typeObject : typeObjectList) {
				if ((lines[i].split(",")[5]).equals(typeObject.getName())) {
					object.setTypeObject(typeObject.getId());
				}
			}
			object.setIsSql((lines[i].split(",")[4].equals("Base Datos")) ? 1 : 0);
			object.setModuleId(release.getModule_id());
			objects.add(object);
		}
		return objects;
	}
	public ArrayList<PReleaseObjectEdit> createObjects(String csv, PReleaseEdit release,
			List<PConfigurationItem> configurationItemList, List<PTypeObject> typeObjectList) throws Exception {

		ArrayList<PReleaseObjectEdit> objects = new ArrayList<PReleaseObjectEdit>();
		String[] lines = csv.split("\n");
		PReleaseObjectEdit object = null;
		for (int i = 0; i < lines.length; i++) { // line
			object = new PReleaseObjectEdit();
			object.setName(lines[i].split(",")[0]); // name
			object.setDescription(lines[i].split(",")[1]); // description
			object.setRevision_SVN(lines[i].split(",")[2]); // Revision_SVN
			object.setRevision_Date(CommonUtils.getSqlDate(lines[i].split(",")[3])); // Timestamp

			for (PConfigurationItem confItem : configurationItemList) {
				if ((lines[i].split(",")[4]).equals(confItem.getName())) {
					object.setItemConfiguration(confItem.getId());
				}
			}
			for (PTypeObject typeObject : typeObjectList) {
				if ((lines[i].split(",")[5]).equals(typeObject.getName())) {
					object.setTypeObject(typeObject.getId());
				}
			}
			object.setIsSql((lines[i].split(",")[4].equals("Base Datos")) ? 1 : 0);
			object.setModuleId(release.getModule_id());
			objects.add(object);
		}
		return objects;
	}

	public ArrayList<MyError> validLine(ArrayList<MyError> errors, String[] line, int i, ReleaseEdit release,
			List<ConfigurationItem> configurationItemList, List<TypeObject> typeObjectList) {
		if (CommonUtils.isSqlDate(line[3].trim()) == null) {
			errors.add(new MyError("Linea# " + (i + 1), "Fecha en formato incorrecto"));
		}
		if (release.existObject(line[0].trim())) {// nombre no exista ya para el release
			errors.add(new MyError("Linea# " + (i + 1) + " Nombre " + (line[0].trim()), "Ya existe"));
		}

		Boolean existItem = false;
		for (ConfigurationItem item : configurationItemList) {
			if (line[4].trim().equals(item.getName())) {
				existItem = true;
			}
		}
		Boolean existObject = false;
		for (TypeObject typeObject : typeObjectList) {
			if (line[5].trim().equals(typeObject.getName())) {
				existObject = true;
			}
		}
		if (!existItem) {// NombreItem exista
			errors.add(new MyError("Linea# " + (i + 1) + " NombreItemConfiguración " + (line[4].trim()), "inválido"));
		}
		if (!existObject) {// NombreTipo exista
			errors.add(new MyError("Linea# " + (i + 1) + " NombreTipo " + (line[5].trim()), "inválido"));
		}
		return errors;
	}

	public ArrayList<MyError> validLine(ArrayList<MyError> errors, String[] line, int i, PReleaseEdit release,
			List<PConfigurationItem> configurationItemList, List<PTypeObject> typeObjectList) {
		if (CommonUtils.isSqlDate(line[3].trim()) == null) {
			errors.add(new MyError("Linea# " + (i + 1), "Fecha en formato incorrecto"));
		}
		if (release.existObject(line[0].trim())) {// nombre no exista ya para el release
			errors.add(new MyError("Linea# " + (i + 1) + " Nombre " + (line[0].trim()), "Ya existe"));
		}

		Boolean existItem = false;
		for (PConfigurationItem item : configurationItemList) {
			if (line[4].trim().equals(item.getName())) {
				existItem = true;
			}
		}
		Boolean existObject = false;
		for (PTypeObject typeObject : typeObjectList) {
			if (line[5].trim().equals(typeObject.getName())) {
				existObject = true;
			}
		}
		if (!existItem) {// NombreItem exista
			errors.add(new MyError("Linea# " + (i + 1) + " NombreItemConfiguración " + (line[4].trim()), "inválido"));
		}
		if (!existObject) {// NombreTipo exista
			errors.add(new MyError("Linea# " + (i + 1) + " NombreTipo " + (line[5].trim()), "inválido"));
		}
		return errors;
	}
	public ArrayList<Release> deleteReleaseDuplicate(ArrayList<Release> list) {
		Boolean exist = false;
		ArrayList<Release> newList = new ArrayList<Release>();
		for (Release release : list) {
			exist = false;
			for (Release releaseNew : newList) {
				if (releaseNew.equals(release)) {
					exist = true;
				}
			}
			if (!exist) {
				newList.add(release);
			}
		}
		return newList;
	}
	
	

	public Boolean existAnotherDependency(List<Object[]> list, ReleaseUser releaseDependency) {
		for (Object[] object : list) {
			if ((Integer) object[0] == releaseDependency.getId())
				return true;
		}
		return false;
	}
	public Boolean existAnotherDependency(List<Object[]> list, PReleaseUser releaseDependency) {
		for (Object[] object : list) {
			if ((Integer) object[0] == releaseDependency.getId())
				return true;
		}
		return false;
	}
}
