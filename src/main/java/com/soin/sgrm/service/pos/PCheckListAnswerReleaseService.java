package com.soin.sgrm.service.pos;

import java.util.List;

import com.soin.sgrm.model.pos.PCheckListAnswerRelease;

public interface PCheckListAnswerReleaseService extends BaseService<Long, PCheckListAnswerRelease>{

	PCheckListAnswerRelease findByIdReleaseAndCheck(Integer idRelease, Long idCheckList);

	List<PCheckListAnswerRelease> findByIdRelease(Integer idRelease);

	Boolean verificactionCheck(List<Long> listId, int idRelease);

}
