package com.soin.sgrm.service.pos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PSystemQaDao;
import com.soin.sgrm.model.pos.PSystemQa;

@Service("PSystemQaService")
@Transactional("transactionManagerPos")
public class PSystemQaServiceImpl implements PSystemQaService{

	@Autowired
	PSystemQaDao dao;
	
	@Override
	public PSystemQa findById(Long id) {
		return dao.getById(id);
	}

	@Override
	public PSystemQa findByKey(String name, String value) {

		return dao.getByKey(name, value);
	}

	@Override
	public List<PSystemQa> findAll() {
		return dao.findAll();
	}

	@Override
	public void save(PSystemQa model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PSystemQa model= findById(id);
		dao.delete(model);
	}

	@Override
	public void update(PSystemQa model) {
		dao.update(model);
	}

}
