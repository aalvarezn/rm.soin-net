package com.soin.sgrm.model.pos;


import java.io.Serializable;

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

@Entity
@Table(name = "BOTON_SISTEMA")
public class PButtonInfra implements Serializable{


	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "boton_sistema_seq")
	@SequenceGenerator(name = "boton_sistema_seq", sequenceName = "boton_sistema_id_seq", allocationSize = 1)
	@Column(name = "ID")
	private Long id;
	
	@Column(name = "NOMBRE")
	private String name;
	
	@Column(name = "NOMBRE_SERVIDOR")
	private String serverName;
	
	@Column(name = "TIPO")
	private String type;

	@Column(name = "ID_CUENTA")
	private String idAccount;
	
	@Column(name = "REGION")
	private String region;
	
	@Column(name = "SECRET_KEY")
	private String secretKey;
	
	@Column(name = "ACCESS_KEY")
	private String accessKey;
	
	@Column(name = "FUNCION_VER_APAGADO")
	private String functionVerificationOff;
	
	@Column(name = "FUNCION_VER_ENCENDIDO")
	private String functionVerificationOn;
	
	@Column(name = "OCI_ID")
	private String ociId;
	
	@Column(name = "TYPE_OCI")
	private String typeOci;
	
	@Column(name="ESTADO")
	private String status;
	
	@Column(name="ESTADO_ANTERIOR")
	private String oldStatus;
	
	@Column(name="INTENTO")
	private int tryAuth;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"SISTEMA_ID\"")
	private PSystemInfo system;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_FUNC_ENC\"")
	private PButtonInfraFunction buttonOn;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_FUNC_APAG\"")
	private PButtonInfraFunction buttonOff;
	

	@Transient
	private int systemId;
	
	@Transient
	private Long functionOffId;
	
	@Transient
	private Long functionOnId;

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

	public PSystemInfo getSystem() {
		return system;
	}

	public void setSystem(PSystemInfo system) {
		this.system = system;
	}

	public int getSystemId() {
		return systemId;
	}

	public void setSystemId(int systemId) {
		this.systemId = systemId;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getIdAccount() {
		return idAccount;
	}

	public void setIdAccount(String idAccount) {
		this.idAccount = idAccount;
	}

	public String getRegion() {
		return region;
	}

	public void setRegion(String region) {
		this.region = region;
	}

	public String getSecretKey() {
		return secretKey;
	}

	public void setSecretKey(String secretKey) {
		this.secretKey = secretKey;
	}

	public String getAccessKey() {
		return accessKey;
	}

	public void setAccessKey(String accessKey) {
		this.accessKey = accessKey;
	}

	public PButtonInfraFunction getButtonOn() {
		return buttonOn;
	}

	public void setButtonOn(PButtonInfraFunction buttonOn) {
		this.buttonOn = buttonOn;
	}

	public PButtonInfraFunction getButtonOff() {
		return buttonOff;
	}

	public void setButtonOff(PButtonInfraFunction buttonOff) {
		this.buttonOff = buttonOff;
	}

	public Long getFunctionOffId() {
		return functionOffId;
	}

	public void setFunctionOffId(Long functionOffId) {
		this.functionOffId = functionOffId;
	}

	public Long getFunctionOnId() {
		return functionOnId;
	}

	public void setFunctionOnId(Long functionOnId) {
		this.functionOnId = functionOnId;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getOldStatus() {
		return oldStatus;
	}

	public void setOldStatus(String oldStatus) {
		this.oldStatus = oldStatus;
	}

	public String getServerName() {
		return serverName;
	}

	public void setServerName(String serverName) {
		this.serverName = serverName;
	}

	public int getTryAuth() {
		return tryAuth;
	}

	public void setTryAuth(int tryAuth) {
		this.tryAuth = tryAuth;
	}

	public String getFunctionVerificationOff() {
		return functionVerificationOff;
	}

	public void setFunctionVerificationOff(String functionVerificationOff) {
		this.functionVerificationOff = functionVerificationOff;
	}

	public String getFunctionVerificationOn() {
		return functionVerificationOn;
	}

	public void setFunctionVerificationOn(String functionVerificationOn) {
		this.functionVerificationOn = functionVerificationOn;
	}

	public String getOciId() {
		return ociId;
	}

	public void setOciId(String ociId) {
		this.ociId = ociId;
	}

	public String getTypeOci() {
		return typeOci;
	}

	public void setTypeOci(String typeOci) {
		this.typeOci = typeOci;
	}

}
