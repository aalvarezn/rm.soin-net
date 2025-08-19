package com.soin.sgrm.dao.pos;

public class PProcessDTO {
	private Long id;
	private String name;

	public PProcessDTO(Long id, String name) {
		this.id = id;
		this.name = name;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}
}

