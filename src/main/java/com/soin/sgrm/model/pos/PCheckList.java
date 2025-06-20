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
@Table(name = "CHECK_LIST")
public class PCheckList implements Serializable{


	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "checklist_seq")
	@SequenceGenerator(name = "checklist_seq", sequenceName = "checklist_id_seq", allocationSize = 1)
	@Column(name = "ID")
	private Long id;
	
	@Column(name = "DESC_PREGUNTA")
	private String descQuestion;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_TIPO\"")
	private PTypeVerification typeVerification;
	

	@Transient
	private Long idType;
	


	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getDescQuestion() {
		return descQuestion;
	}

	public void setDescQuestion(String descQuestion) {
		this.descQuestion = descQuestion;
	}

	public PTypeVerification getTypeVerification() {
		return typeVerification;
	}

	public void setTypeVerification(PTypeVerification typeVerification) {
		this.typeVerification = typeVerification;
	}

	public Long getIdType() {
		return idType;
	}

	public void setIdType(Long idType) {
		this.idType = idType;
	}
	
	
}
