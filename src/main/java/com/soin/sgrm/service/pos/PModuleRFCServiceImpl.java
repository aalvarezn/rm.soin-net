package com.soin.sgrm.service.pos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PModuleRFCDao;

import com.soin.sgrm.model.pos.PModuleRFC;


@Transactional("transactionManagerPos")
@Service("PModuleRFCService")
public class PModuleRFCServiceImpl implements PModuleRFCService{

	@Autowired
	PModuleRFCDao dao;
	
	@Override
	public PModuleRFC findById(Long id) {
		
		return dao.getById(id);
	}

	@Override
	public PModuleRFC findByKey(String name, String value) {
	
		return dao.getByKey(name, value);
	}

	@Override
	public List<PModuleRFC> findAll() {
		
		return dao.findAll();
	}

	@Override
	public void save(PModuleRFC model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PModuleRFC model=findById(id);
		dao.delete(model);
		
	}

	@Override
	public void update(PModuleRFC model) {
		dao.update(model);
	}

	@Override
	public boolean verificationRegisterRFC(Long rfcId, Long moduleId, Long processId) {
		
		return dao.verificationRegisterRFC(rfcId,moduleId,processId);
	}

	@Override
	public void deleteAllByRFC(Long id) {
		dao.deleteAllByRFC(id);
		
	}

	@Override
	public List<PModuleRFC> findByIdRFC(Long id) {
		return dao.findByIdRFC(id);
	}

}
