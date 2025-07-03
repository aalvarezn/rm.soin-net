package com.soin.sgrm.service.pos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PModuleOperationDao;

import com.soin.sgrm.model.pos.PModuleOperation;


@Transactional("transactionManagerPos")
@Service("PModuleOperationService")
public class PModuleOperationServiceImpl implements PModuleOperationService{

	@Autowired
	PModuleOperationDao dao;
	
	@Override
	public PModuleOperation findById(Long id) {
		
		return dao.getById(id);
	}

	@Override
	public PModuleOperation findByKey(String name, String value) {
	
		return dao.getByKey(name, value);
	}

	@Override
	public List<PModuleOperation> findAll() {
		
		return dao.findAll();
	}

	@Override
	public void save(PModuleOperation model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PModuleOperation model=findById(id);
		dao.delete(model);
		
	}

	@Override
	public void update(PModuleOperation model) {
		dao.update(model);
	}

}
