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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.GenericGenerator;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.soin.sgrm.exception.Sentry;

@Entity
@Table(name = "MODULOS")
public class PModuleOperation implements Serializable{


	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "modulos_seq")
	@SequenceGenerator(name = "modulos_seq", sequenceName = "modulos_id_seq", allocationSize = 1)
	@Column(name = "ID")
	private Long id;
	
	@Column(name = "NOMBRE")
	private String name;
	
	@Column(name = "DESCRIPCION")
	private String description;
	
	@Column(name = "ESTADO")
	private boolean status = true;
	
	@ManyToMany(fetch = FetchType.EAGER)
	@Fetch(value = FetchMode.SUBSELECT)
	@JoinTable(name = "MODULO_PROCESO", joinColumns = {
			@JoinColumn(name = "\"ID_MODULO\"") }, inverseJoinColumns = { @JoinColumn(name = "\"ID_PROCESO\"") })
	@OrderBy("id ASC")
	private Set<PProcess> processList = new HashSet<PProcess>();
	
	@Transient
	List<Long> processId;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public List<Long> getProcessId() {
		return processId;
	}

	public void setProcessId(String processId) {
		ObjectMapper mapper = new ObjectMapper();
		try {
			List<Long> jsonList = mapper.readValue(processId, new TypeReference<List<Long>>() {
			});
			this.processId = jsonList;
		} catch (Exception e) {
			this.processId = null;
			Sentry.capture(e, "userIncidence");
		}
	}
	
	public void checkProcessListExists(Set<PProcess> processListNew) {
		this.processList.retainAll(processListNew);
		// Agrego los nuevos usuarios
		for (PProcess processObject : processListNew) {
			if (!existProcessList(processObject.getId())) {
				this.processList.add(processObject);
			}
		}
	}
	public boolean existProcessList(Long id) {
		for (PProcess processObject : this.processList) {
			if (processObject.getId() == id) {
				return true;
			}
		}
		return false;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public boolean isStatus() {
		return status;
	}

	public void setStatus(boolean status) {
		this.status = status;
	}

	public Set<PProcess> getProcessList() {
		return processList;
	}

	public void setProcessList(Set<PProcess> processList) {
		this.processList = processList;
	}
	
}
