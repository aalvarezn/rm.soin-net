package com.soin.sgrm.service.pos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PModuleReleaseDao;

import com.soin.sgrm.model.pos.PModuleRelease;


@Transactional("transactionManagerPos")
@Service("PModuleReleaseService")
public class PModuleReleaseServiceImpl implements PModuleReleaseService{

	@Autowired
	PModuleReleaseDao dao;
	
	@Override
	public PModuleRelease findById(Long id) {
		
		return dao.getById(id);
	}

	@Override
	public PModuleRelease findByKey(String name, String value) {
	
		return dao.getByKey(name, value);
	}

	@Override
	public List<PModuleRelease> findAll() {
		
		return dao.findAll();
	}

	@Override
	public void save(PModuleRelease model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PModuleRelease model=findById(id);
		dao.delete(model);
		
	}

	@Override
	public void update(PModuleRelease model) {
		dao.update(model);
	}

	@Override
	public List<PModuleRelease> findByIdRelease(Integer idRelease) {
		return dao.findByIdRelease(idRelease);
	}

	@Override
	public void deleteAllByRelease(Integer id) {
		dao.deleteAllByRelease(id);
	}

	@Override
	public boolean verificationRegister(Integer releaseId, Long moduleId, Long processId) {
		return dao.verificationRegister(releaseId,moduleId,processId);
	}

}
