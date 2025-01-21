package com.soin.sgrm.service.pos;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PTypeLicenseDao;
import com.soin.sgrm.model.pos.PButtonInfra;
import com.soin.sgrm.model.pos.PTypeLicense;

@Service("PTypeLicenseService")
@Transactional("transactionManagerPos")
public class PTypeLicenseServiceImpl implements PTypeLicenseService{

	@Autowired
	PTypeLicenseDao dao;
	
	@Override
	public PTypeLicense findById(Long id) {
		return dao.getById(id);
	}

	@Override
	public PTypeLicense findByKey(String name, String value) {

		return dao.getByKey(name, value);
	}

	@Override
	public List<PTypeLicense> findAll() {
		return dao.findAll();
	}

	@Override
	public void save(PTypeLicense model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PTypeLicense model= findById(id);
		dao.delete(model);
	}

	@Override
	public void update(PTypeLicense model) {
		dao.update(model);
	}
}
