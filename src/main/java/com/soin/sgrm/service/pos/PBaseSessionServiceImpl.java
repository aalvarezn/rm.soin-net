package com.soin.sgrm.service.pos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.api.services.sheets.v4.Sheets.Spreadsheets.GetByDataFilter;
import com.soin.sgrm.dao.pos.PBaseSessionDao;
import com.soin.sgrm.dao.pos.PTrafficSessionDao;
import com.soin.sgrm.model.pos.PBaseSession;
import com.soin.sgrm.model.pos.PTrafficSession;

@Service("PBaseSessionService")
@Transactional("transactionManagerPos")
public class PBaseSessionServiceImpl implements PBaseSessionService{

	@Autowired
	PBaseSessionDao dao;

	@Override
	public PBaseSession findById(Long id) {
	
		return dao.getById(id);
	}

	@Override
	public PBaseSession findByKey(String name, String value) {
		
		return dao.getByKey(name, value);
	}

	@Override
	public List<PBaseSession> findAll() {
		
		return dao.findAll();
	}

	@Override
	public void save(PBaseSession model) {
		dao.save(model);
		
	}

	@Override
	public void delete(Long id) {
		PBaseSession model = findById(id);
		dao.delete(model);
	}

	@Override
	public void update(PBaseSession model) {
		dao.update(model);
	}

	@Override
	public List<PBaseSession> listByUserOrderBySystem(Integer userId) {
		
		return dao.listByUserOrderBySystem(userId);
	}
	
}
