package com.soin.sgrm.service.pos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PEnvironmentQaDao;
import com.soin.sgrm.model.pos.PEnvironmentQa;

@Service("PEnvironmentQaService")
@Transactional("transactionManagerPos")
public class PEnvironmentQaServiceImpl implements PEnvironmentQaService{

	@Autowired
	PEnvironmentQaDao dao;
	
	@Override
	public PEnvironmentQa findById(Long id) {
		return dao.getById(id);
	}

	@Override
	public PEnvironmentQa findByKey(String name, String value) {

		return dao.getByKey(name, value);
	}

	@Override
	public List<PEnvironmentQa> findAll() {
		return dao.findAll();
	}

	@Override
	public void save(PEnvironmentQa model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PEnvironmentQa model= findById(id);
		dao.delete(model);
	}

	@Override
	public void update(PEnvironmentQa model) {
		dao.update(model);
	}
}
