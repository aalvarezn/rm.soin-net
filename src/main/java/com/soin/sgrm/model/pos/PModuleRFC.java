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
@Table(name = "MODULO_RFC")
public class PModuleRFC implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "modulo_rfc_seq")
	@SequenceGenerator(name = "modulo_rfc_seq", sequenceName = "modulo_rfc_id_seq", allocationSize = 1)
	@Column(name = "ID")
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_MODULO\"", nullable = true)
	private PModuleOperation module;
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_PROCESO\"", nullable = true)
	private PProcess process;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_RFC\"", nullable = true)
	private PRFC_WithoutRelease rfc;

	@Transient
	private Long rfcId;
	@Transient
	private Long processId;
	@Transient
	private Long moduleId;
	
	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public PModuleOperation getModule() {
		return module;
	}

	public void setModule(PModuleOperation module) {
		this.module = module;
	}

	public PProcess getProcess() {
		return process;
	}

	public void setProcess(PProcess process) {
		this.process = process;
	}

	public PRFC_WithoutRelease getRfc() {
		return rfc;
	}

	public void setRfc(PRFC_WithoutRelease rfc) {
		this.rfc = rfc;
	}

	public Long getRfcId() {
		return rfcId;
	}

	public void setRfcId(Long rfcId) {
		this.rfcId = rfcId;
	}

	public Long getProcessId() {
		return processId;
	}

	public void setProcessId(Long processId) {
		this.processId = processId;
	}

	public Long getModuleId() {
		return moduleId;
	}

	public void setModuleId(Long moduleId) {
		this.moduleId = moduleId;
	}

	public void setId(Integer id) {
		this.id = id;
	}

    
}
