package com.soin.sgrm.service.pos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soin.sgrm.dao.StatusIncidenceDao;
import com.soin.sgrm.dao.StatusRequestDao;
import com.soin.sgrm.dao.pos.POptionDao;
import com.soin.sgrm.dao.pos.PStatusIncidenceDao;
import com.soin.sgrm.model.StatusIncidence;
import com.soin.sgrm.model.StatusRequest;
import com.soin.sgrm.model.pos.POption;
import com.soin.sgrm.model.pos.PStatusIncidence;

@Transactional("transactionManagerPos")
@Service("POptionService")
public class POptionServiceImpl implements POptionService{

	@Autowired
	POptionDao dao;
	
	@Override
	public POption findById(Long id) {
		
		return dao.getById(id);
	}

	@Override
	public POption findByKey(String name, String value) {
	
		return dao.getByKey(name, value);
	}

	@Override
	public List<POption> findAll() {
		
		return dao.findAll();
	}

	@Override
	public void save(POption model) {
		dao.save(model);
	}

	@Override
	public void delete(Long id) {
		POption model=findById(id);
		dao.delete(model);
		
	}

	@Override
	public void update(POption model) {
		dao.update(model);
	}


}
