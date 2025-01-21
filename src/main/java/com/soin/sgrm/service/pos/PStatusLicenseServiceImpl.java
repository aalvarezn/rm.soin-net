package com.soin.sgrm.service.pos;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PStatusLicenseDao;
import com.soin.sgrm.model.pos.PStatusLicense;

@Service("PStatusLicenseService")
@Transactional("transactionManagerPos")
public class PStatusLicenseServiceImpl implements PStatusLicenseService{

	@Autowired
	PStatusLicenseDao dao;
	
	@Override
	public PStatusLicense findById(Long id) {
		return dao.getById(id);
	}

	@Override
	public PStatusLicense findByKey(String name, String value) {

		return dao.getByKey(name, value);
	}

	@Override
	public List<PStatusLicense> findAll() {
		return dao.findAll();
	}

	@Override
	public void save(PStatusLicense model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PStatusLicense model= findById(id);
		dao.delete(model);
	}

	@Override
	public void update(PStatusLicense model) {
		dao.update(model);
	}
}
