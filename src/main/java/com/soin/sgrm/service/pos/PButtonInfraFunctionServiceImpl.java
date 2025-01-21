package com.soin.sgrm.service.pos;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.pos.PButtonInfraFunctionDao;
import com.soin.sgrm.model.pos.PButtonInfra;
import com.soin.sgrm.model.pos.PButtonInfraFunction;

@Service("PButtonInfraFunctionService")
@Transactional("transactionManagerPos")
public class PButtonInfraFunctionServiceImpl implements PButtonInfraFunctionService{

	@Autowired
	PButtonInfraFunctionDao dao;
	
	@Override
	public PButtonInfraFunction findById(Long id) {
		return dao.getById(id);
	}

	@Override
	public PButtonInfraFunction findByKey(String name, String value) {

		return dao.getByKey(name, value);
	}

	@Override
	public List<PButtonInfraFunction> findAll() {
		return dao.findAll();
	}

	@Override
	public void save(PButtonInfraFunction model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		PButtonInfraFunction model= findById(id);
		dao.delete(model);
	}

	@Override
	public void update(PButtonInfraFunction model) {
		dao.update(model);
	}

	@Override
	public List<PButtonInfraFunction> listButtons(Long id) {
		return dao.listButtons(id);
	}




}
