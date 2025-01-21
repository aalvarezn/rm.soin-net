package com.soin.sgrm.service.pos;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PPeriodDao;
import com.soin.sgrm.model.pos.PPeriod;

@Service("PPeriodService")
@Transactional("transactionManagerPos")
public class PPeriodServiceImpl implements PPeriodService{

	@Autowired
	PPeriodDao dao;
	
	@Override
	public PPeriod findById(Long id) {
		return dao.getById(id);
	}

	@Override
	public PPeriod findByKey(String name, String value) {

		return dao.getByKey(name, value);
	}

	@Override
	public List<PPeriod> findAll() {
		return dao.findAll();
	}

	@Override
	public void save(PPeriod model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PPeriod model= findById(id);
		dao.delete(model);
	}

	@Override
	public void update(PPeriod model) {
		dao.update(model);
	}
}
