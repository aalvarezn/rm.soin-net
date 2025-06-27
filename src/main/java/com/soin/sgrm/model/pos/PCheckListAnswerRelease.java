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

import org.hibernate.annotations.GenericGenerator;

@Entity
@Table(name = "CHECKLIST_RESPUESTA_RELEASE")
public class PCheckListAnswerRelease implements Serializable{


	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "checklist_respuesta_seq")
	@SequenceGenerator(name = "checklist_respuesta_seq", sequenceName = "checklist_respuesta_id_seq", allocationSize = 1)
	@Column(name = "ID")
	private Long id;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_CHECK\"")
	private PCheckList checkList;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_OPCIONES\"")
	private POption option;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_RELEASE\"")
	private PReleaseSummaryMin release;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public PCheckList getCheckList() {
		return checkList;
	}

	public void setCheckList(PCheckList checkList) {
		this.checkList = checkList;
	}

	public POption getOption() {
		return option;
	}

	public void setOption(POption option) {
		this.option = option;
	}

	public PReleaseSummaryMin getRelease() {
		return release;
	}

	public void setRelease(PReleaseSummaryMin release) {
		this.release = release;
	}
	
}
