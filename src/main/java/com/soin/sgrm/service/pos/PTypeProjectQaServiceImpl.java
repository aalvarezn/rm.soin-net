package com.soin.sgrm.service.pos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PTypeProjectQaDao;
import com.soin.sgrm.model.pos.PTypeProjectQa;

@Service("PTypeProjectQaService")
@Transactional("transactionManagerPos")
public class PTypeProjectQaServiceImpl implements PTypeProjectQaService{

	@Autowired
	PTypeProjectQaDao dao;
	
	@Override
	public PTypeProjectQa findById(Long id) {
		return dao.getById(id);
	}

	@Override
	public PTypeProjectQa findByKey(String name, String value) {

		return dao.getByKey(name, value);
	}

	@Override
	public List<PTypeProjectQa> findAll() {
		return dao.findAll();
	}

	@Override
	public void save(PTypeProjectQa model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PTypeProjectQa model= findById(id);
		dao.delete(model);
	}

	@Override
	public void update(PTypeProjectQa model) {
		dao.update(model);
	}
}
