package com.soin.sgrm.model.pos;


import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.GenericGenerator;

@Entity
@Table(name = "BOTON_FUNCION")
public class PButtonInfraFunction implements Serializable{


	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(generator = "increment")
	@GenericGenerator(name = "increment", strategy = "increment")
	@Column(name = "ID")
	private Long id;
	
	@Column(name = "NOMBRE")
	private String name;
	
	@Column(name = "FUNCION")
	private String function;

	
	@Column(name = "DESCRIPCION")
	private String description;
	
	@Column(name = "COLOR")
	private String color;
	
	@Column(name = "ESTADO")
	private boolean status;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "\"ID_BOTON\"")
	private PButtonInfra button;
	

	@Transient
	private Long buttonId;
	
	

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

	public String getFunction() {
		return function;
	}

	public void setFunction(String function) {
		this.function = function;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	
	public PButtonInfra getButton() {
		return button;
	}

	public void setButton(PButtonInfra button) {
		this.button = button;
	}

	public Long getButtonId() {
		return buttonId;
	}

	public void setButtonId(Long buttonId) {
		this.buttonId = buttonId;
	}

	public String getColor() {
		return color;
	}

	public void setColor(String color) {
		this.color = color;
	}

	public boolean getStatus() {
		return status;
	}

	public void setStatus(boolean status) {
		this.status = status;
	}



}
