package com.soin.sgrm.service.pos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PModuleOperationDao;
import com.soin.sgrm.dao.pos.PProcessDao;
import com.soin.sgrm.model.pos.PModuleOperation;
import com.soin.sgrm.model.pos.PProcess;


@Transactional("transactionManagerPos")
@Service("PProcessService")
public class PProcessServiceImpl implements PProcessService{

	@Autowired
	PProcessDao dao;
	
	@Override
	public PProcess findById(Long id) {
		
		return dao.getById(id);
	}

	@Override
	public PProcess findByKey(String name, String value) {
	
		return dao.getByKey(name, value);
	}

	@Override
	public List<PProcess> findAll() {
		
		return dao.findAll();
	}

	@Override
	public void save(PProcess model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PProcess model=findById(id);
		dao.delete(model);
		
	}

	@Override
	public void update(PProcess model) {
		dao.update(model);
	}

}
