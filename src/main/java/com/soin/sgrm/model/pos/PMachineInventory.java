package com.soin.sgrm.model.pos;

import java.io.Serializable;
import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.Size;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.validator.constraints.NotEmpty;
import org.springframework.format.annotation.DateTimeFormat;

import com.soin.sgrm.utils.Constant;

@Entity
@Table(name = "INVENTARIO_MAQUINAS")
public class PMachineInventory implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "inventario_maquinas_seq")
	@SequenceGenerator(name = "inventario_maquinas_seq", sequenceName = "inventario_maquinas_id_seq", allocationSize = 1)
	@Column(name = "ID")
	private Long id;

	@Column(name = "NOMBRE_ACTIVO")
	@NotEmpty(message = Constant.EMPTY)
	@Size(max = 100, message = "Máximo 100 caracteres.")
	private String name;
	
	@DateTimeFormat(pattern = "dd-MM-yyyy")
	@Column(name = "INGRESO_ACTIVO")
	private Timestamp entryActive;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_TIPO\"", nullable = false)
	private PTypeActives typeActive;
	
	@Column(name = "UBICACION")
	private String ubication;
	
	@Column(name = "PROVEEDOR_MARCA")
	private String brand;
	
	@Column(name = "IDENTIFICADOR")
	private String uniqueIdentifier;
	
	@Column(name = "MODELO")
	private String model;

	@Column(name = "SISTEMA_OPERATIVO")
	private String operativeSystem;
	
	@Column(name = "PROPIETARIO")
	private String owner;
	
	@Column(name = "RESPONSABLE")
	private String responsible;
	
	@Column(name = "UBICACION_AUTO")
	private String authorizedLocation;
	
	@Column(name = "ETIQUETADO_INFO")
	private String labelingInfo;
	
	@Column(name = "PERIODICIDAD")
	private String periodicity;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_ESTADO\"", nullable = false)
	private PStatusActive statusActive;
	
	@Column(name = "CRITICIDAD")
	private String criticality;
	
	@Column(name = "DESCRIPCION_ACTIVO")
	private String descriptionActive;
	
	@Column(name = "TOTAL_MAQUINAS")
	private Integer totalMachines;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_SISTEMA\"", nullable = false)
	private PSystem system;
	
	@Column(name = "REGION")
	private String region;
	
	@Column(name = "AZ")
	private String az;
	
	@Column(name = "FLAVOR_NAME")
	private String flavorName;
	
	@Column(name = "VCPUS")
	private String vcpus;
	
	@Column(name = "MEMORY")
	private String memory;
	
	@Column(name = "IMAGE")
	private String image;
	
	@Column(name = "OS")
	private String os;
	
	@Column(name = "OS_TYPE")
	private String osType;
	
	@DateTimeFormat(pattern = "dd-MM-yyyy")
	@Column(name = "CREATED")
	private Timestamp created;

	@Transient
	private int systemId;
	
	@Transient
	private Long typeActiveId;
	
	@Transient
	private Long statusActiveId;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Timestamp getEntryActive() {
		return entryActive;
	}

	public void setEntryActive(Timestamp entryActive) {
		this.entryActive = entryActive;
	}

	public PTypeActives getTypeActive() {
		return typeActive;
	}

	public void setTypeActive(PTypeActives typeActive) {
		this.typeActive = typeActive;
	}

	public String getUbication() {
		return ubication;
	}

	public void setUbication(String ubication) {
		this.ubication = ubication;
	}

	public String getBrand() {
		return brand;
	}

	public void setBrand(String brand) {
		this.brand = brand;
	}

	public String getUniqueIdentifier() {
		return uniqueIdentifier;
	}

	public void setUniqueIdentifier(String uniqueIdentifier) {
		this.uniqueIdentifier = uniqueIdentifier;
	}

	public String getModel() {
		return model;
	}

	public void setModel(String model) {
		this.model = model;
	}

	public String getOperativeSystem() {
		return operativeSystem;
	}

	public void setOperativeSystem(String operativeSystem) {
		this.operativeSystem = operativeSystem;
	}

	public String getOwner() {
		return owner;
	}

	public void setOwner(String owner) {
		this.owner = owner;
	}

	public String getResponsible() {
		return responsible;
	}

	public void setResponsible(String responsible) {
		this.responsible = responsible;
	}

	public String getAuthorizedLocation() {
		return authorizedLocation;
	}

	public void setAuthorizedLocation(String authorizedLocation) {
		this.authorizedLocation = authorizedLocation;
	}

	public String getLabelingInfo() {
		return labelingInfo;
	}

	public void setLabelingInfo(String labelingInfo) {
		this.labelingInfo = labelingInfo;
	}

	public String getPeriodicity() {
		return periodicity;
	}

	public void setPeriodicity(String periodicity) {
		this.periodicity = periodicity;
	}

	public PStatusActive getStatusActive() {
		return statusActive;
	}

	public void setStatusActive(PStatusActive statusActive) {
		this.statusActive = statusActive;
	}

	public String getCriticality() {
		return criticality;
	}

	public void setCriticality(String criticality) {
		this.criticality = criticality;
	}

	public String getDescriptionActive() {
		return descriptionActive;
	}

	public void setDescriptionActive(String descriptionActive) {
		this.descriptionActive = descriptionActive;
	}

	public Integer getTotalMachines() {
		return totalMachines;
	}

	public void setTotalMachines(Integer totalMachines) {
		this.totalMachines = totalMachines;
	}

	public PSystem getSystem() {
		return system;
	}

	public void setSystem(PSystem system) {
		this.system = system;
	}

	public String getRegion() {
		return region;
	}

	public void setRegion(String region) {
		this.region = region;
	}

	public String getAz() {
		return az;
	}

	public void setAz(String az) {
		this.az = az;
	}

	public String getFlavorName() {
		return flavorName;
	}

	public void setFlavorName(String flavorName) {
		this.flavorName = flavorName;
	}

	public String getVcpus() {
		return vcpus;
	}

	public void setVcpus(String vcpus) {
		this.vcpus = vcpus;
	}

	public String getMemory() {
		return memory;
	}

	public void setMemory(String memory) {
		this.memory = memory;
	}

	public String getImage() {
		return image;
	}

	public void setImage(String image) {
		this.image = image;
	}

	public String getOs() {
		return os;
	}

	public void setOs(String os) {
		this.os = os;
	}

	public String getOsType() {
		return osType;
	}

	public void setOsType(String osType) {
		this.osType = osType;
	}

	public Timestamp getCreated() {
		return created;
	}

	public void setCreated(Timestamp created) {
		this.created = created;
	}

	public int getSystemId() {
		return systemId;
	}

	public void setSystemId(int systemId) {
		this.systemId = systemId;
	}

	public Long getTypeActiveId() {
		return typeActiveId;
	}

	public void setTypeActiveId(Long typeActiveId) {
		this.typeActiveId = typeActiveId;
	}

	public Long getStatusActiveId() {
		return statusActiveId;
	}

	public void setStatusActiveId(Long statusActiveId) {
		this.statusActiveId = statusActiveId;
	}
	
}
