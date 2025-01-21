package com.soin.sgrm.service.pos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PButtonInfralogDao;
import com.soin.sgrm.model.pos.PButtonInfraLog;

@Transactional("transactionManagerPos")
@Service("PButtonInfralogService")
public class PButtonInfralogServiceImpl  implements PButtonInfralogService{
	@Autowired
	PButtonInfralogDao dao;
	
	@Override
	public  PButtonInfraLog findById(Long id) {
		
		return dao.getById(id);
	}

	@Override
	public PButtonInfraLog findByKey(String name, String value) {
	
		return dao.getByKey(name, value);
	}

	@Override
	public List<PButtonInfraLog> findAll() {
		
		return dao.findAll();
	}

	@Override
	public void save(PButtonInfraLog model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PButtonInfraLog model=findById(id);
		dao.delete(model);
	}

	@Override
	public void update(PButtonInfraLog model) {
		dao.update(model);
	}

}
