<template>
  <div class="students-page">
    <div class="page-intro">
      <div>
        <h2>学生档案</h2>
        <p>维护学生基础信息，支持按学号或姓名搜索，按专业和状态筛选。</p>
      </div>
      <el-button v-if="isAdmin" type="primary" icon="el-icon-plus" @click="openCreate">
        新增学生
      </el-button>
    </div>

    <el-alert
      v-if="!isAdmin"
      class="readonly-banner"
      type="info"
      :closable="false"
      show-icon
      title="当前为只读账号：可以查看和搜索，新增、编辑、删除仅管理员可操作。"
    />

    <section class="filter-card">
      <el-form
        :inline="true"
        class="filter-form"
        @submit.native.prevent="handleSearch"
      >
        <el-form-item label="关键词">
          <el-input
            v-model.trim="filters.keyword"
            class="filter-keyword"
            prefix-icon="el-icon-search"
            placeholder="学号或姓名"
            clearable
            maxlength="50"
          />
        </el-form-item>
        <el-form-item label="专业">
          <el-select
            v-model="filters.major"
            class="filter-select"
            placeholder="全部专业"
            clearable
          >
            <el-option
              v-for="major in majorOptions"
              :key="major"
              :label="major"
              :value="major"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="filters.status"
            class="filter-status"
            placeholder="全部状态"
            clearable
          >
            <el-option
              v-for="status in statusOptions"
              :key="status"
              :label="status"
              :value="status"
            />
          </el-select>
        </el-form-item>
        <el-form-item class="filter-actions">
          <el-button
            type="primary"
            native-type="submit"
            icon="el-icon-search"
            :loading="loading"
          >
            查询
          </el-button>
          <el-button icon="el-icon-refresh-left" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </section>

    <section class="table-card">
      <div class="table-toolbar">
        <div>
          <h3>学生列表</h3>
          <p>共 {{ total }} 条记录</p>
        </div>
        <el-button icon="el-icon-refresh" :loading="loading" @click="loadStudents">
          刷新
        </el-button>
      </div>

      <el-table
        v-loading="loading"
        class="student-table"
        :data="rows"
        row-key="id"
        stripe
        empty-text="没有找到符合条件的学生"
      >
        <el-table-column prop="studentNo" label="学号" width="110" />
        <el-table-column prop="name" label="姓名" width="90" />
        <el-table-column prop="gender" label="性别" width="60" />
        <el-table-column
          prop="major"
          label="专业"
          min-width="190"
          show-overflow-tooltip
        />
        <el-table-column prop="grade" label="年级" width="76">
          <template slot-scope="{ row }">{{ row.grade }} 级</template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="125" />
        <el-table-column prop="status" label="状态" width="80">
          <template slot-scope="{ row }">
            <el-tag
              :type="statusTagType(row.status)"
              size="small"
              effect="light"
            >
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="updatedAt" label="最近更新" width="145">
          <template slot-scope="{ row }">
            <span class="time-cell">{{ formatDateTime(row.updatedAt) }}</span>
          </template>
        </el-table-column>
        <el-table-column
          label="操作"
          fixed="right"
          align="center"
          :width="isAdmin ? 152 : 74"
        >
          <template slot-scope="{ row }">
            <el-button type="text" size="small" @click="openDetail(row)">
              查看
            </el-button>
            <template v-if="isAdmin">
              <el-button type="text" size="small" @click="openEdit(row)">
                编辑
              </el-button>
              <el-button
                type="text"
                size="small"
                class="danger-link"
                @click="handleDelete(row)"
              >
                删除
              </el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          :current-page="page"
          :page-size="size"
          :page-sizes="[5, 10, 20, 50]"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </section>

    <el-dialog :visible.sync="detailVisible" title="学生详情" width="640px">
      <div v-if="detailStudent" class="detail-content">
        <div class="detail-heading">
          <span class="detail-avatar">{{ detailStudent.name.slice(0, 1) }}</span>
          <div>
            <strong>{{ detailStudent.name }}</strong>
            <small>{{ detailStudent.studentNo }} · {{ detailStudent.major }}</small>
          </div>
          <el-tag :type="statusTagType(detailStudent.status)" size="small" effect="light">
            {{ detailStudent.status }}
          </el-tag>
        </div>

        <el-descriptions :column="2" border size="medium">
          <el-descriptions-item label="性别">
            {{ detailStudent.gender }}
          </el-descriptions-item>
          <el-descriptions-item label="年级">
            {{ detailStudent.grade }} 级
          </el-descriptions-item>
          <el-descriptions-item label="手机号">
            {{ detailStudent.phone }}
          </el-descriptions-item>
          <el-descriptions-item label="邮箱">
            {{ detailStudent.email }}
          </el-descriptions-item>
          <el-descriptions-item label="专业" :span="2">
            {{ detailStudent.major }}
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">
            {{ detailStudent.remark || '—' }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDateTime(detailStudent.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="更新时间">
            {{ formatDateTime(detailStudent.updatedAt) }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template slot="footer">
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <student-form-dialog
      :visible.sync="formVisible"
      :student="editingStudent"
      @saved="handleSaved"
    />
  </div>
</template>

<script>
import { authState } from '@/store/auth';
import { deleteStudent, fetchStudents } from '@/api/students';
import StudentFormDialog from '@/components/StudentFormDialog.vue';

export default {
  name: 'Students',
  components: {
    StudentFormDialog
  },
  data() {
    return {
      loading: false,
      rows: [],
      total: 0,
      page: 1,
      size: 10,
      filters: {
        keyword: '',
        major: '',
        status: ''
      },
      majorOptions: [
        '计算机科学与技术',
        '软件工程',
        '数据科学与大数据技术',
        '人工智能',
        '网络工程',
        '电子信息工程'
      ],
      statusOptions: ['在读', '休学', '毕业'],
      detailVisible: false,
      detailStudent: null,
      formVisible: false,
      editingStudent: null
    };
  },
  computed: {
    isAdmin() {
      return Boolean(authState.user && authState.user.role === 'ADMIN');
    }
  },
  mounted() {
    this.loadStudents();
  },
  methods: {
    buildParams() {
      const params = {
        page: this.page,
        size: this.size
      };
      const keyword = this.filters.keyword.trim();
      if (keyword) {
        params.keyword = keyword;
      }
      if (this.filters.major) {
        params.major = this.filters.major;
      }
      if (this.filters.status) {
        params.status = this.filters.status;
      }
      return params;
    },
    async loadStudents() {
      this.loading = true;
      try {
        const data = await fetchStudents(this.buildParams());
        this.rows = data.records || [];
        this.total = Number(data.total) || 0;
        this.page = data.page;
        this.size = data.size;
      } catch (error) {
        // The Axios interceptor already shows the error message.
      } finally {
        this.loading = false;
      }
    },
    handleSearch() {
      this.page = 1;
      this.loadStudents();
    },
    handleReset() {
      this.filters = { keyword: '', major: '', status: '' };
      this.page = 1;
      this.loadStudents();
    },
    handleSizeChange(size) {
      this.size = size;
      this.page = 1;
      this.loadStudents();
    },
    handlePageChange(page) {
      this.page = page;
      this.loadStudents();
    },
    openCreate() {
      this.editingStudent = null;
      this.formVisible = true;
    },
    openEdit(row) {
      this.editingStudent = { ...row };
      this.formVisible = true;
    },
    openDetail(row) {
      this.detailStudent = row;
      this.detailVisible = true;
    },
    handleSaved({ mode }) {
      if (mode === 'create') {
        this.filters = { keyword: '', major: '', status: '' };
        this.page = 1;
      }
      this.loadStudents();
    },
    handleDelete(row) {
      this.$confirm(
        `确定删除学生「${row.name}」（${row.studentNo}）吗？删除后无法恢复。`,
        '删除确认',
        {
          confirmButtonText: '删除',
          cancelButtonText: '取消',
          type: 'warning',
          confirmButtonClass: 'el-button--danger'
        }
      )
        .then(async () => {
          try {
            await deleteStudent(row.id);
            this.$message.success('删除成功');
            if (this.rows.length === 1 && this.page > 1) {
              this.page -= 1;
            }
            await this.loadStudents();
          } catch (error) {
            // The Axios interceptor already shows the error message.
          }
        })
        .catch(() => {});
    },
    formatDateTime(value) {
      if (!value) {
        return '—';
      }
      return String(value).replace('T', ' ').slice(0, 16);
    },
    statusTagType(status) {
      const mapping = {
        在读: 'success',
        休学: 'warning',
        毕业: 'info'
      };
      return mapping[status] || 'info';
    }
  }
};
</script>

<style scoped>
.students-page {
  width: 100%;
}

.page-intro {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 18px;
}

.page-intro h2 {
  margin: 0;
  color: #1e293b;
  font-size: 24px;
  font-weight: 700;
  letter-spacing: -0.02em;
}

.page-intro p {
  max-width: 620px;
  margin: 8px 0 0;
  color: #64748b;
  font-size: 13px;
  line-height: 1.6;
}

.readonly-banner {
  margin-bottom: 18px;
}

.filter-card,
.table-card {
  border: 1px solid #e8edf6;
  border-radius: 16px;
  background: #ffffff;
  box-shadow: 0 10px 30px rgba(15, 23, 42, 0.04);
}

.filter-card {
  margin-bottom: 18px;
  padding: 18px 22px 6px;
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-start;
}

.filter-form .el-form-item {
  margin-bottom: 12px;
  margin-right: 18px;
}

.filter-form ::v-deep .el-form-item__label {
  padding-right: 8px;
  color: #64748b;
  font-weight: 500;
}

.filter-keyword {
  width: 220px;
}

.filter-select {
  width: 190px;
}

.filter-status {
  width: 140px;
}

.filter-actions .el-button {
  min-width: 86px;
}

.table-card {
  padding: 22px 24px 20px;
}

.table-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.table-toolbar h3 {
  margin: 0;
  color: #334155;
  font-size: 16px;
  font-weight: 600;
}

.table-toolbar p {
  margin: 5px 0 0;
  color: #94a3b8;
  font-size: 12px;
}

.student-table {
  width: 100%;
  border-radius: 10px;
}

.danger-link {
  color: #e05252;
}

.danger-link:hover,
.danger-link:focus {
  color: #c53030;
}

.time-cell {
  color: #64748b;
  font-size: 12px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

.detail-heading {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 18px;
}

.detail-avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 46px;
  height: 46px;
  border-radius: 14px;
  color: #2f6fed;
  font-size: 18px;
  font-weight: 700;
  background: #edf4ff;
}

.detail-heading strong {
  display: block;
  color: #1e293b;
  font-size: 16px;
  font-weight: 600;
}

.detail-heading small {
  display: block;
  margin-top: 4px;
  color: #94a3b8;
  font-size: 12px;
}

.detail-heading .el-tag {
  margin-left: auto;
  border-radius: 999px;
}

.detail-content ::v-deep .el-descriptions-item__label.is-bordered-label {
  width: 90px;
  color: #64748b;
  background: #f8fafc;
}

@media (max-width: 900px) {
  .page-intro {
    align-items: flex-start;
    flex-direction: column;
  }

  .filter-form .el-form-item {
    margin-right: 0;
  }

  .filter-card {
    padding: 16px 14px 4px;
  }

  .filter-form {
    flex-direction: column;
  }

  .filter-form .el-form-item {
    width: 100%;
  }

  .filter-form ::v-deep .el-form-item__content {
    flex: 1;
  }

  .filter-keyword,
  .filter-select,
  .filter-status {
    width: 100%;
  }

  .filter-actions ::v-deep .el-form-item__content {
    margin-left: 0 !important;
  }

  .filter-actions .el-button {
    flex: 1;
  }

  .table-card {
    padding: 18px 14px;
  }

  .pagination-wrap {
    justify-content: flex-start;
    overflow-x: auto;
    padding-bottom: 4px;
  }
}
</style>
