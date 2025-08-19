package com.soin.sgrm.model.pos;

import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OrderBy;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.Size;

import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.CascadeType;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.validator.constraints.NotEmpty;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.soin.sgrm.exception.Sentry;
import com.soin.sgrm.utils.Constant;

@Entity
@Table(name = "SISTEMAS_SISTEMA")
public class PSystem implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sistemas_sistema_seq")
	@SequenceGenerator(name = "sistemas_sistema_seq", sequenceName = "sistemas_sistema_id_seq", allocationSize = 1)
	@Column(name = "ID")
	private int id;

	@Column(name = "CODIGO")
	@NotEmpty(message = Constant.EMPTY)
	@Size(max = 50, message = "Máximo 50 caracteres.")
	private String code;

	@Column(name = "NOMBRE")
	@NotEmpty(message = Constant.EMPTY)
	@Size(max = 50, message = "Máximo 50 caracteres.")
	private String name;

	@Column(name = "NOMECLATURA_VIEJA")
	private Boolean nomenclature;

	@Column(name = "IMPORTAR_OBJETOS_BASE_DATOS")
	private Boolean importObjects;

	@Column(name = "REQUIERE_COMANDOS_PERSONALEB6A")
	private Boolean customCommands;

	@Column(name = "ES_AIA")
	private Boolean isAIA;

	@Column(name = "ES_BO")
	private Boolean isBO;

	@Column(name = "OBSERVACIONES_ADICIONALES_1441")
	private Boolean additionalObservations;

	@Column(name = "INSTRUCCIONES_INSTALACION_665F")
	private Boolean installationInstructions;
	
	@Column(name = "CHECK_LIST")
	private Boolean haveCheckList;
	
	@Column(name = "MODULO")
	private Boolean haveModule;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"LIDER_TECNICO_ID\"", nullable = true)
	private PUser leader;

	@ManyToOne(fetch = FetchType.EAGER)
	@Cascade({ CascadeType.EVICT })
	@JoinColumn(name = "\"PROYECTO_ID\"", nullable = true)
	private PProject proyect;
	
	@ManyToMany(fetch = FetchType.EAGER)
	@Fetch(value = FetchMode.SUBSELECT)
	@JoinTable(name = "CHECKLIST_SISTEMA", joinColumns = {
			@JoinColumn(name = "\"ID_SISTEMA\"") }, inverseJoinColumns = { @JoinColumn(name = "\"ID_CHECK\"") })
	private Set<PCheckList> checkList = new HashSet<PCheckList>();

	@ManyToMany(fetch = FetchType.EAGER)
	@Fetch(value = FetchMode.SUBSELECT)
	@JoinTable(name = "SISTEMAS_SISTEMA_EQUIPO_TR2580", joinColumns = {
			@JoinColumn(name = "\"SISTEMA_ID\"") }, inverseJoinColumns = { @JoinColumn(name = "\"CUSTOMUSER_ID\"") })
	private Set<PUser> userTeam = new HashSet<PUser>();

	@ManyToMany(fetch = FetchType.EAGER)
	@Fetch(value = FetchMode.SUBSELECT)
	@JoinTable(name = "SISTEMAS_SISTEMA_GESTORES", joinColumns = {
			@JoinColumn(name = "\"SISTEMA_ID\"") }, inverseJoinColumns = { @JoinColumn(name = "\"CUSTOMUSER_ID\"") })
	private Set<PUser> managers = new HashSet<PUser>();

	@ManyToMany(fetch = FetchType.EAGER)
	@Fetch(value = FetchMode.SUBSELECT)
	@JoinTable(name = "SISTEMA_GESTORINCIDENCIA", joinColumns = {
			@JoinColumn(name = "\"SISTEMA_ID\"") }, inverseJoinColumns = { @JoinColumn(name = "\"CUSTOMUSER_ID\"") })
	private Set<PUser> managersIncidence = new HashSet<PUser>();
	
	@ManyToMany(fetch = FetchType.EAGER)
	@Fetch(value = FetchMode.SUBSELECT)
	@JoinTable(name = "SISTEMA_USUARIOINCIDENCIA", joinColumns = {
			@JoinColumn(name = "\"SISTEMA_ID\"") }, inverseJoinColumns = { @JoinColumn(name = "\"CUSTOMUSER_ID\"") })
	private Set<PUser> usersIncidence = new HashSet<PUser>();
	
	@ManyToMany(fetch = FetchType.EAGER)
	@Fetch(value = FetchMode.SUBSELECT)
	@JoinTable(name = "SISTEMA_GRUPOATENCION", joinColumns = {
			@JoinColumn(name = "\"ID_SISTEMA\"") }, inverseJoinColumns = { @JoinColumn(name = "\"ID_GRUPO\"") })
	private Set<PAttentionGroup> attentionGroup = new HashSet<PAttentionGroup>();
	
	@ManyToMany(fetch = FetchType.EAGER)
	@Fetch(value = FetchMode.SUBSELECT)
	@JoinTable(name = "SISTEMA_CORREO", joinColumns = { @JoinColumn(name = "\"SISTEMA_ID\"") }, inverseJoinColumns = {
			@JoinColumn(name = "\"CORREO_ID\"") })
	private Set<PEmailTemplate> emailTemplate = new HashSet<PEmailTemplate>();
	@ManyToMany(fetch = FetchType.EAGER)
	@Fetch(value = FetchMode.SUBSELECT)
	@JoinTable(name = "MODULO_SISTEMA", joinColumns = {
			@JoinColumn(name = "\"ID_SISTEMA\"") }, inverseJoinColumns = { @JoinColumn(name = "\"ID_MODULO\"") })
	@OrderBy("id ASC")
	private Set<PModuleOperation> moduleList = new HashSet<PModuleOperation>();
	
	@Transient
	List<Long> moduleId;
	
	@Transient
	List<Integer> managersId;

	@Transient
	List<Integer> userTeamId;
	
	@Transient
	List<Integer> userIncidenceId;
	
	@Transient
	List<Integer> managersIncidenceId;
	
	@Transient
	List<Long> attentionGroupId;

	@Transient
	List<Long> checksListId;
	
	@Transient
	Integer leaderId;

	@Transient
	Integer proyectId;
	
	@Transient
	Long typePetitionId;

	@Transient
	Integer emailId;

	@Transient
	String sigesCode;
	
	@Transient
	Long sigesId;
	
	@Transient
	Long checkId;
	
	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Boolean getNomenclature() {
		return nomenclature;
	}

	public void setNomenclature(Boolean nomenclature) {
		this.nomenclature = nomenclature;
	}

	public PProject getProyect() {
		return proyect;
	}

	public void setProyect(PProject proyect) {
		this.proyect = proyect;
	}

	public Boolean getImportObjects() {
		return importObjects;
	}

	public void setImportObjects(Boolean importObjects) {
		this.importObjects = importObjects;
	}

	public Boolean getCustomCommands() {
		return customCommands;
	}

	public void setCustomCommands(Boolean customCommands) {
		this.customCommands = customCommands;
	}

	public Boolean getIsAIA() {
		return isAIA;
	}

	public void setIsAIA(Boolean isAIA) {
		this.isAIA = isAIA;
	}

	public Boolean getIsBO() {
		return isBO;
	}

	public void setIsBO(Boolean isBO) {
		this.isBO = isBO;
	}

	public Boolean getAdditionalObservations() {
		return additionalObservations;
	}

	public void setAdditionalObservations(Boolean additionalObservations) {
		this.additionalObservations = additionalObservations;
	}

	public Boolean getInstallationInstructions() {
		return installationInstructions;
	}

	public void setInstallationInstructions(Boolean installationInstructions) {
		this.installationInstructions = installationInstructions;
	}

	public PUser getLeader() {
		return leader;
	}

	public void setLeader(PUser leader) {
		this.leader = leader;
	}

	public Set<PUser> getUserTeam() {
		return userTeam;
	}

	public void setUserTeam(Set<PUser> userTeam) {
		this.userTeam = userTeam;
	}

	public Set<PUser> getManagers() {
		return managers;
	}

	public void setManagers(Set<PUser> managers) {
		this.managers = managers;
	}

	public Set<PEmailTemplate> getEmailTemplate() {
		return emailTemplate;
	}

	public void setEmailTemplate(Set<PEmailTemplate> emailTemplate) {
		this.emailTemplate = emailTemplate;
	}

	public Set<PUser> getManagersIncidence() {
		return managersIncidence;
	}

	public void setManagersIncidence(Set<PUser> managersIncidence) {
		this.managersIncidence = managersIncidence;
	}

	public Set<PUser> getUsersIncidence() {
		return usersIncidence;
	}

	public void setUsersIncidence(Set<PUser> usersIncidence) {
		this.usersIncidence = usersIncidence;
	}

	
	

	public Set<PAttentionGroup> getAttentionGroup() {
		return attentionGroup;
	}

	public void setAttentionGroup(Set<PAttentionGroup> attentionGroup) {
		this.attentionGroup = attentionGroup;
	}
	
	public List<Long> getAttentionGroupId() {
		return attentionGroupId;
	}
	
	
	public List<Long> getChecksListId() {
		return checksListId;
	}

	public void setChecksListId(List<Long> checksListId) {
		this.checksListId = checksListId;
	}

	public void setAttentionGroupId(String attentionId) {
		ObjectMapper mapper = new ObjectMapper();
		try {
			List<Long> jsonList = mapper.readValue(attentionId, new TypeReference<List<Long>>() {
			});
			this.attentionGroupId = jsonList;
		} catch (Exception e) {
			this.attentionGroupId = null;
			Sentry.capture(e, "attentionGroup");
		}
	}
	
	public List<Integer> getManagersId() {
		return managersId;
	}
	public void setManagersId(String managersId) {
		ObjectMapper mapper = new ObjectMapper();
		try {
			List<Integer> jsonList = mapper.readValue(managersId, new TypeReference<List<Integer>>() {
			});
			this.managersId = jsonList;
		} catch (Exception e) {
			this.managersId = null;
			Sentry.capture(e, "managers");
		}
	}

	public List<Integer> getUserTeamId() {
		return userTeamId;
	}

	public void setUserTeamId(String userTeamId) {
		ObjectMapper mapper = new ObjectMapper();
		try {
			List<Integer> jsonList = mapper.readValue(userTeamId, new TypeReference<List<Integer>>() {
			});
			this.userTeamId = jsonList;
		} catch (Exception e) {
			this.userTeamId = null;
			Sentry.capture(e, "userTeam");
		}
	}

	public List<Integer> getManagersIncidenceId() {
		return managersId;
	}

	public void setManagersIncidenceId(String managersIncidenceId) {
		ObjectMapper mapper = new ObjectMapper();
		try {
			List<Integer> jsonList = mapper.readValue(managersIncidenceId, new TypeReference<List<Integer>>() {
			});
			this.managersId = jsonList;
		} catch (Exception e) {
			this.managersId = null;
			Sentry.capture(e, "managersIncidence");
		}
	}
	
	

	public List<Integer> getUserIncidenceId() {
		return userTeamId;
	}

	public void setUserIncidenceId(String userIncidenceId) {
		ObjectMapper mapper = new ObjectMapper();
		try {
			List<Integer> jsonList = mapper.readValue(userIncidenceId, new TypeReference<List<Integer>>() {
			});
			this.userTeamId = jsonList;
		} catch (Exception e) {
			this.userTeamId = null;
			Sentry.capture(e, "userIncidence");
		}
	}

	public Integer getLeaderId() {
		return leaderId;
	}

	public void setLeaderId(Integer leaderId) {
		this.leaderId = leaderId;
	}

	public Integer getProyectId() {
		return proyectId;
	}

	public void setProyectId(Integer proyectId) {
		this.proyectId = proyectId;
	}

	public Integer getEmailId() {
		return emailId;
	}

	public void setEmailId(Integer emailId) {
		this.emailId = emailId;
	}
	

	public void checkTeamsExists(Set<PUser> usersNews) {
		this.userTeam.retainAll(usersNews);
		// Agrego los nuevos usuarios
		for (PUser user : usersNews) {
			if (!existUserTeam(user.getId())) {
				this.userTeam.add(user);
			}
		}
	}
	public void checkCheckListExists(Set<PCheckList> checkListNew) {
		this.checkList.retainAll(checkListNew);
		// Agrego los nuevos usuarios
		for (PCheckList checkListObject : checkListNew) {
			if (!existCheckList(checkListObject.getId())) {
				this.checkList.add(checkListObject);
			}
		}
	}
	public boolean existCheckList(Long id) {
		for (PCheckList checkListObject : this.checkList) {
			if (checkListObject.getId() == id) {
				return true;
			}
		}
		return false;
	}
	
	public boolean existUserTeam(Integer id) {
		for (PUser user : this.userTeam) {
			if (user.getId() == id) {
				return true;
			}
		}
		return false;
	}

	public void checkManagersExists(Set<PUser> managersNews) {
		this.managers.retainAll(managersNews);
		// Agrego los nuevos usuarios
		for (PUser user : managersNews) {
			if (!existUserManager(user.getId())) {
				this.managers.add(user);
			}
		}
	}

	public boolean existUserManager(Integer id) {
		for (PUser user : this.managers) {
			if (user.getId() == id) {
				return true;
			}
		}
		return false;
	}
	
	public void checkUserIncidenceExists(Set<PUser> usersNews) {
		this.usersIncidence.retainAll(usersNews);
		// Agrego los nuevos usuarios
		for (PUser user : usersNews) {
			if (!existUserIncidence(user.getId())) {
				this.usersIncidence.add(user);
			}
		}
	}

	public boolean existUserIncidence(Integer id) {
		for (PUser user : this.usersIncidence) {
			if (user.getId() == id) {
				return true;
			}
		}
		return false;
	}

	public void checkManagersIncidenceExists(Set<PUser> managersNews) {
		this.managersIncidence.retainAll(managersNews);
		// Agrego los nuevos usuarios
		for (PUser user : managersNews) {
			if (!existManagerIncidence(user.getId())) {
				this.managersIncidence.add(user);
			}
		}
	}

	public boolean existManagerIncidence(Integer id) {
		for (PUser user : this.managersIncidence) {
			if (user.getId() == id) {
				return true;
			}
		}
		return false;
	}
	
	public void checkattentionGroupExists(Set<PAttentionGroup> attentionGroupNew) {
		this.attentionGroup.retainAll(attentionGroupNew);
		// Agrego los nuevos grupos
		for (PAttentionGroup attention : attentionGroupNew) {
			if (!existAttentionGroup(attention.getId())) {
				this.attentionGroup.add(attention);
			}
		}
	}

	public boolean existAttentionGroup(Long id) {
		for (PAttentionGroup attention : this.attentionGroup) {
			if (attention.getId() == id) {
				return true;
			}
		}
		return false;
	}
	
	public void changeEmail(PEmailTemplate email) {
		this.emailTemplate.retainAll(new HashSet<PEmailTemplate>());
		if(email != null) {
			this.emailTemplate.add(email);
		}
	}

	public Long getTypePetitionId() {
		return typePetitionId;
	}

	public void setTypePetitionId(Long typePetitionId) {
		this.typePetitionId = typePetitionId;
	}

	public String getSigesCode() {
		return sigesCode;
	}

	public void setSigesCode(String sigesCode) {
		this.sigesCode = sigesCode;
	}

	public Long getSigesId() {
		return sigesId;
	}

	public void setSigesId(Long sigesId) {
		this.sigesId = sigesId;
	}

	public Set<PCheckList> getCheckList() {
		return checkList;
	}

	public void setCheckList(Set<PCheckList> checkList) {
		this.checkList = checkList;
	}

	public Long getCheckId() {
		return checkId;
	}

	public void setCheckId(Long checkId) {
		this.checkId = checkId;
	}

	public Boolean getHaveCheckList() {
		return haveCheckList;
	}

	public void setHaveCheckList(Boolean haveCheckList) {
		this.haveCheckList = haveCheckList;
	}
	
	public List<Long> getModuleId() {
		return moduleId;
	}

	public void setModuleId(String moduleId) {
		ObjectMapper mapper = new ObjectMapper();
		try {
			List<Long> jsonList = mapper.readValue(moduleId, new TypeReference<List<Long>>() {
			});
			this.moduleId = jsonList;
		} catch (Exception e) {
			this.moduleId = null;
			Sentry.capture(e, "moduleId");
		}
	}
	
	public void checkModuleListExists(Set<PModuleOperation> moduleListNew) {
		this.moduleList.retainAll(moduleListNew);
		// Agrego los nuevos usuarios
		for (PModuleOperation moduleObject : moduleListNew) {
			if (!existModuleList(moduleObject.getId())) {
				this.moduleList.add(moduleObject);
			}
		}
	}
	public boolean existModuleList(Long id) {
		for (PModuleOperation ModuleObject : this.moduleList) {
			if (ModuleObject.getId() == id) {
				return true;
			}
		}
		return false;
	}

	public Boolean getHaveModule() {
		return haveModule;
	}

	public void setHaveModule(Boolean haveModule) {
		this.haveModule = haveModule;
	}

	public Set<PModuleOperation> getModuleList() {
		return moduleList;
	}

	public void setModuleList(Set<PModuleOperation> moduleList) {
		this.moduleList = moduleList;
	}


}
