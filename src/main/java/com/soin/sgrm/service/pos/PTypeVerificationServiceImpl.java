package com.soin.sgrm.service.pos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PTypeVerificationDao;

import com.soin.sgrm.model.pos.PTypeVerification;


@Transactional("typeVerificationManagerPos")
@Service("PTypeVerificationService")
public class PTypeVerificationServiceImpl implements PTypeVerificationService{

	@Autowired
	PTypeVerificationDao dao;
	
	@Override
	public PTypeVerification findById(Long id) {
		
		return dao.getById(id);
	}

	@Override
	public PTypeVerification findByKey(String name, String value) {
	
		return dao.getByKey(name, value);
	}

	@Override
	public List<PTypeVerification> findAll() {
		
		return dao.findAll();
	}

	@Override
	public void save(PTypeVerification model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PTypeVerification model=findById(id);
		dao.delete(model);
		
	}

	@Override
	public void update(PTypeVerification model) {
		dao.update(model);
	}

}
