package com.soin.sgrm.service.pos;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PTypeActivesDao;
import com.soin.sgrm.model.pos.PTypeActives;

@Service("PTypeActivesService")
@Transactional("transactionManagerPos")
public class PTypeActivesServiceImpl implements PTypeActivesService{

	@Autowired
	PTypeActivesDao dao;
	
	@Override
	public PTypeActives findById(Long id) {
		return dao.getById(id);
	}

	@Override
	public PTypeActives findByKey(String name, String value) {

		return dao.getByKey(name, value);
	}

	@Override
	public List<PTypeActives> findAll() {
		return dao.findAll();
	}

	@Override
	public void save(PTypeActives model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PTypeActives model= findById(id);
		dao.delete(model);
	}

	@Override
	public void update(PTypeActives model) {
		dao.update(model);
	}
}
