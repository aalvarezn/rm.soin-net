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

import org.springframework.format.annotation.DateTimeFormat;

@Entity
@Table(name = "INVENTARIO_LICENCIAS")
public class PUserInventory implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "inventario_usuarios_seq")
	@SequenceGenerator(name = "inventario_usuarios_seq", sequenceName = "inventario_usuarios_id_seq", allocationSize = 1)
	@Column(name = "ID")
	private Long id;

	@Column(name = "LICENCIA")
	private String nameUser;

	@DateTimeFormat(pattern = "dd-MM-yyyy")
	@Column(name = "INGRESO_LICENCIA")
	private Timestamp licenseUpdate;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_TIPO\"", nullable = false)
	private PTypeLicense typeLicense;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_ESTADO\"", nullable = false)
	private PStatusLicense status;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_SISTEMA\"", nullable = false)
	private PSystemInfo system;

	@Column(name = "PERIODO_RENOVACION")
	private String periodRenewal;
	
	@Column(name = "CONTACTO_RESPONSABLE")
	private String responsableContact;

	@DateTimeFormat(pattern = "dd-MM-yyyy")
	@Column(name = "FECHA_ULTIMA_RENOVA")
	private Timestamp lastRenewalDate;

	@DateTimeFormat(pattern = "dd-MM-yyyy")
	@Column(name = "FECHA_PROXIMA_RENOVA")
	private Timestamp nextRenewalDate;

	@Column(name = "DESCRIPCION")
	private String description;

	
	@Transient
	private Long statusId;

	@Transient
	private Integer systemId;

	@Transient
	private Long periodId;
	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNameUser() {
		return nameUser;
	}

	public void setNameUser(String nameUser) {
		this.nameUser = nameUser;
	}

	

	public PSystemInfo getSystem() {
		return system;
	}

	public void setSystem(PSystemInfo system) {
		this.system = system;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Long getStatusId() {
		return statusId;
	}

	public void setStatusId(Long statusId) {
		this.statusId = statusId;
	}

	public Integer getSystemId() {
		return systemId;
	}

	public void setSystemId(Integer systemId) {
		this.systemId = systemId;
	}

	public Long getPeriodId() {
		return periodId;
	}

	public void setPeriodId(Long periodId) {
		this.periodId = periodId;
	}

	public Timestamp getLastRenewalDate() {
		return lastRenewalDate;
	}

	public void setLastRenewalDate(Timestamp lastRenewalDate) {
		this.lastRenewalDate = lastRenewalDate;
	}

	public Timestamp getNextRenewalDate() {
		return nextRenewalDate;
	}

	public void setNextRenewalDate(Timestamp nextRenewalDate) {
		this.nextRenewalDate = nextRenewalDate;
	}

	public Timestamp getLicenseUpdate() {
		return licenseUpdate;
	}

	public void setLicenseUpdate(Timestamp licenseUpdate) {
		this.licenseUpdate = licenseUpdate;
	}

	public PTypeLicense getTypeLicense() {
		return typeLicense;
	}

	public void setTypeLicense(PTypeLicense typeLicense) {
		this.typeLicense = typeLicense;
	}

	public PStatusLicense getStatus() {
		return status;
	}

	public void setStatus(PStatusLicense status) {
		this.status = status;
	}

	public String getPeriodRenewal() {
		return periodRenewal;
	}

	public void setPeriodRenewal(String periodRenewal) {
		this.periodRenewal = periodRenewal;
	}

	public String getResponsableContact() {
		return responsableContact;
	}

	public void setResponsableContact(String responsableContact) {
		this.responsableContact = responsableContact;
	}	
	
	
}
